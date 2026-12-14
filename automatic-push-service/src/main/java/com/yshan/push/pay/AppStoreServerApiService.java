package com.yshan.push.pay;

import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.ECDSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.yshan.push.pay.dto.AppStoreTransactionInfo;
import com.yshan.push.pay.dto.AppleApiException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import javax.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.interfaces.ECPrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.*;

/**
 * 新版App Store Server API 服务类，
 * 需要使用 JWT 认证，适用于 iOS 15+ 和 macOS 12+ 的应用内购买验证和订阅管理。
 * 需要在 App Store Connect 配置密钥：
 * 获取 Key ID / Issuer ID：App Store Connect → 用户和访问 → 集成 → App 内购买
 * 标签页 → 点击 "+" 生成密钥，下载 .p8 文件。Issuer ID 就是页面顶部显示的 Team ID（UUID 格式）。
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AppStoreServerApiService {

    @Value("${apple.iap.key-id}")
    private String keyId;

    @Value("${apple.iap.issuer-id}")
    private String issuerId;

    @Value("${apple.iap.bundle-id}")
    private String bundleId;

//    @Value("${apple.iap.sandbox:true}")
//    private boolean sandbox;

    @Value("${apple.iap.private-key}")
    private Resource privateKeyResource;

    @Value("${apple.iap.url}")
    private String requestUrl;

    private static final String PRODUCTION_BASE_URL     = "https://api.storekit.itunes.apple.com";
    private static final String SANDBOX_BASE_URL        = "https://api.storekit-sandbox.itunes.apple.com";
    private static final int APPLE_RETRYABLE_INTERNAL_ERROR = 5000001;
    private static final int MAX_RETRY_ATTEMPTS = 3;

    private ECPrivateKey ecPrivateKey;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
//    private final ObjectMapper objectMapper = new ObjectMapper()
//                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    @PostConstruct
    public void init() throws Exception {
        String pem = StreamUtils.copyToString(
                privateKeyResource.getInputStream(), StandardCharsets.UTF_8);
        // 去掉 PEM 头尾和换行
        String stripped = pem
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s+", "");
        byte[] keyBytes = Base64.getDecoder().decode(stripped);
        ecPrivateKey = (ECPrivateKey) KeyFactory.getInstance("EC")
                .generatePrivate(new PKCS8EncodedKeySpec(keyBytes));
        log.info("Apple IAP 私钥加载成功");
    }

    // ──────────────────────────────────────────────────────────
    // 生成 JWT（每次调用 Apple API 前调用，有效期 1000 秒）
    // ──────────────────────────────────────────────────────────
    private String generateJwt() throws JOSEException {
        long now = System.currentTimeMillis() / 1000;
        JWSHeader header = new JWSHeader.Builder(JWSAlgorithm.ES256)
                .keyID(keyId)
                .type(new JOSEObjectType("JWT"))
                .build();
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer(issuerId)
                .issueTime(new Date(now * 1000))
                .expirationTime(new Date((now + 1000) * 1000))//检查 JWT 令牌有效期‌：苹果要求 JWT exp（过期时间）与 iat（签发时间）间隔‌不超过 20 分钟‌。若令牌生成后未立即使用或缓存时间过长，将直接导致 401 错误 。
                .audience("appstoreconnect-v1")
                .claim("bid", bundleId)
                .build();
        SignedJWT jwt = new SignedJWT(header, claims);
        jwt.sign(new ECDSASigner(ecPrivateKey));
        return jwt.serialize();
    }


    /**
    * 双环境自动验证事务。先尝试生产环境；交易不存在，或生产环境可重试错误耗尽后，再尝试沙盒环境。
     * @param transactionId
     * @param originalTransactionId
     * @return
     */
    public AppStoreTransactionInfo verifyTransactionWithFallback(String transactionId, String originalTransactionId) {
        log.info("Apple IAP 开始双环境验证: transactionId={}, originalTransactionId={}",
                transactionId, originalTransactionId);
        try {
            return getTransaction(false, transactionId, originalTransactionId);
        } catch (AppleApiException e) {
            int status = e.getRawStatusCode();
            boolean shouldTrySandbox = status == HttpStatus.NOT_FOUND.value()
                    || getAppleErrorCode(e.getResponseBody()) == APPLE_RETRYABLE_INTERNAL_ERROR;

            if (shouldTrySandbox) {
                log.info("Apple IAP 生产环境验证未完成，尝试沙盒环境: status={}, appleErrorCode={}, transactionId={}",
                        status, getAppleErrorCode(e.getResponseBody()), transactionId);
                try {
                    AppStoreTransactionInfo transaction = getTransaction(true, transactionId, originalTransactionId);
                    log.info("Apple IAP 沙盒环境验证成功: transactionId={}", transactionId);
                    return transaction;
                } catch (AppleApiException sandboxException) {
                    log.error("Apple IAP 沙盒环境验证失败: status={}, transactionId={}, body={}",
                            sandboxException.getRawStatusCode(), transactionId, sandboxException.getResponseBody());
                    throw sandboxException;
                }
            }

            log.error("Apple IAP 生产环境验证失败，不执行沙盒降级: status={}, transactionId={}, body={}",
                    status, transactionId, e.getResponseBody());
            throw e;
        }
    }


    /**
     * 验证 Apple 交易
     * 策略1: GET /inApps/v1/transactions/{transactionId}  ← 直接用 transactionId 查
     * 策略2: GET /inApps/v2/history/{originalTransactionId} ← 仅当 original 与 tx 不同时
     */
    public AppStoreTransactionInfo getTransaction(boolean sandbox, String transactionId, String originalTransactionId) {
        AppleApiException notFoundException = null;

        // ---- 策略1：v1/transactions（推荐，transactionId 直查） ----
        try {
            String url = "";
            if(sandbox) {
                url = SANDBOX_BASE_URL + "/inApps/v1/transactions/" + transactionId;
            } else {
                url = PRODUCTION_BASE_URL + "/inApps/v1/transactions/" + transactionId;
            }
            log.info("Apple IAP 验证 [v1/transactions]: {}", url);

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(generateJwt());
            headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

            ResponseEntity<Map> resp = executeAppleGetWithRetry(url, headers,
                    sandbox ? "Sandbox" : "Production");
            log.info("Apple v1/transactions 响应: {}", JSONObject.toJSONString(resp));

            // v1/transactions 响应：{ "signedTransactionInfo": "JWS..." }
            String signedTx = (String) resp.getBody().get("signedTransactionInfo");
            if (signedTx == null || signedTx.isEmpty()) {
                throw new RuntimeException("Apple 返回的 signedTransactionInfo 为空");
            }
            Map<String, Object> payload = decodeJwsPayload(signedTx);
            log.info("Apple IAP v1 验证成功: signedTransactionInfo={}", JSONObject.toJSONString(payload));
            return decodeJws(signedTx, AppStoreTransactionInfo.class);
//            return mapToTransactionInfo(payload);

        } catch (HttpStatusCodeException e) {
            int status = e.getRawStatusCode();
            log.warn("Apple v1/transactions 验证失败: environment={}, status={}, transactionId={}, body={}",
                    sandbox ? "Sandbox" : "Production", status, transactionId, e.getResponseBodyAsString());
            if (status != HttpStatus.NOT_FOUND.value()) {
                throw new AppleApiException(status, e.getResponseBodyAsString());
            }
            notFoundException = new AppleApiException(status, e.getResponseBodyAsString());
        } catch (Exception e) {
            log.info("Apple v1/transactions 验证异常: {}", e.getMessage(), e);
            throw new RuntimeException("Apple 交易验证失败: " + e.getMessage());
        }

        // ---- 策略2：v2/history（originalTransactionId 与 transactionId 不同时才有意义） ----
        boolean hasDistinctOriginal = originalTransactionId != null
                && !originalTransactionId.isEmpty()
                && !originalTransactionId.equals(transactionId);
        log.info("Apple IAP 验证: transactionId={}, originalTransactionId={}, hasDistinctOriginal={}",
                transactionId, originalTransactionId, hasDistinctOriginal);
        if (hasDistinctOriginal) {
            try {
//                String historyUrl = requestUrl + "/inApps/v2/history/" + originalTransactionId
//                        + "?sort=DESCENDING";
                String historyUrl = "";
                if(sandbox) {
                    historyUrl = SANDBOX_BASE_URL + "/inApps/v2/history/" + originalTransactionId + "?sort=DESCENDING";
                } else {
                    historyUrl = PRODUCTION_BASE_URL + "/inApps/v2/history/" + originalTransactionId + "?sort=DESCENDING";
                }
                log.info("Apple IAP 验证 [v2/history]: {}", historyUrl);

                HttpHeaders headers = new HttpHeaders();
                headers.setBearerAuth(generateJwt());
                headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

                ResponseEntity<Map> resp = executeAppleGetWithRetry(historyUrl, headers,
                        sandbox ? "Sandbox" : "Production");

                List<String> signedTxList = (List<String>) resp.getBody().get("signedTransactions");
                if (signedTxList != null) {
                    for (String signedTx : signedTxList) {
                        Map<String, Object> p = decodeJwsPayload(signedTx);
                        if (transactionId.equals(String.valueOf(p.get("transactionId")))) {
                            log.info("Apple IAP v2/history 找到匹配交易: {}", transactionId);
                            return mapToTransactionInfo(p);
                        }
                    }
                }
                log.info("v2/history 历史记录中未找到 transactionId={}", transactionId);
            } catch (HttpStatusCodeException e2) {
                int status = e2.getRawStatusCode();
                log.warn("Apple v2/history 验证失败: environment={}, status={}, originalTransactionId={}, body={}",
                        sandbox ? "Sandbox" : "Production", status, originalTransactionId,
                        e2.getResponseBodyAsString());
                if (status != HttpStatus.NOT_FOUND.value()) {
                    throw new AppleApiException(status, e2.getResponseBodyAsString());
                }
                notFoundException = new AppleApiException(status, e2.getResponseBodyAsString());
            } catch (Exception e2) {
                log.info("Apple v2/history 验证异常: {}", e2.getMessage(), e2);
                throw new RuntimeException("Apple 交易历史验证失败: " + e2.getMessage(), e2);
            }
        }

        throw notFoundException;
    }

    private ResponseEntity<Map> executeAppleGetWithRetry(String url, HttpHeaders headers, String environment) {
        for (int attempt = 1; attempt <= MAX_RETRY_ATTEMPTS; attempt++) {
            try {
                return restTemplate.exchange(
                        url, HttpMethod.GET, new HttpEntity<>(headers), Map.class);
            } catch (HttpStatusCodeException e) {
                if (!isRetryableAppleError(e) || attempt == MAX_RETRY_ATTEMPTS) {
                    throw e;
                }

                long delayMillis = 200L * attempt;
                log.warn("Apple API 返回可重试错误: environment={}, status={}, attempt={}/{}, delayMs={}, body={}",
                        environment, e.getRawStatusCode(), attempt, MAX_RETRY_ATTEMPTS,
                        delayMillis, e.getResponseBodyAsString());
                try {
                    Thread.sleep(delayMillis);
                } catch (InterruptedException interruptedException) {
                    Thread.currentThread().interrupt();
                    throw new AppleApiException("Apple API 重试等待被中断", interruptedException);
                }
            }
        }
        throw new IllegalStateException("Apple API 重试流程异常结束");
    }

    private boolean isRetryableAppleError(HttpStatusCodeException exception) {
        if (!exception.getStatusCode().is5xxServerError()) {
            return false;
        }
        return getAppleErrorCode(exception.getResponseBodyAsString()) == APPLE_RETRYABLE_INTERNAL_ERROR;
    }

    private int getAppleErrorCode(String responseBody) {
        if (responseBody == null || responseBody.isEmpty()) {
            return -1;
        }
        try {
            return objectMapper.readTree(responseBody).path("errorCode").asInt(-1);
        } catch (Exception parseException) {
            log.warn("无法解析 Apple API 错误响应: body={}", responseBody);
            return -1;
        }
    }

    /**
     * 通过 originalTransactionId 查询交易历史，找到匹配的 transactionId
     * v2/history 对 StoreKit 1 数字型 transactionId 兼容性更好
     */
    public AppStoreTransactionInfo getTransactionV2(String transactionId, String originalTransactionId) {
        // 首次购买时 originalTransactionId == transactionId，直接可用
        // 升级/续费时需要用首次购买的 originalTransactionId 查历史
        String effectiveOriginalTxId = (originalTransactionId != null && !originalTransactionId.isEmpty())
                ? originalTransactionId : transactionId;

//        String baseUrl = requestUrl;
        String url = requestUrl + "/inApps/v2/history/" + effectiveOriginalTxId
                + "?sort=DESCENDING&productType=AUTO_RENEWABLE_SUBSCRIPTION";

        log.info("调用 Apple API (v2/history): {}, originalTxId={}, lookupTxId={}",
                url, effectiveOriginalTxId, transactionId);

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(generateJwt());
            headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

            ResponseEntity<Map> response = restTemplate.exchange(
                    url, HttpMethod.GET,
                    new HttpEntity<>(headers),
                    Map.class
            );

            // 遍历 signedTransactions，找到匹配 transactionId 的那条
            List<String> signedTransactions = (List<String>) response.getBody().get("signedTransactions");
            if (signedTransactions == null || signedTransactions.isEmpty()) {
                throw new RuntimeException("Apple 交易历史为空，originalTransactionId=" + effectiveOriginalTxId);
            }

            for (String signedTx : signedTransactions) {
                // signedTransactions 是 JWS 格式，需要解码 payload
                Map<String, Object> txPayload = decodeJwsPayload(signedTx);
                String txId = String.valueOf(txPayload.get("transactionId"));
                if (transactionId.equals(txId)) {
                    return mapToTransactionInfo(txPayload);
                }
            }

            // 找不到精确匹配时，用最新的一条（首次购买时 transactionId == originalTransactionId）
            log.warn("未找到精确匹配的 transactionId={}，使用历史第一条", transactionId);
            Map<String, Object> latest = decodeJwsPayload(signedTransactions.get(0));
            return mapToTransactionInfo(latest);

        } catch (Exception e) {
            log.error("Apple API 返回错误: body={}", e.getMessage());
            throw new RuntimeException("Apple 交易验证失败: " + e.getMessage());
        }
    }

    // ──────────────────────────────────────────────────────────
    // 验证单笔交易（替代 verifyReceipt）
    // GET /inApps/v1/transactions/{transactionId}
    // ──────────────────────────────────────────────────────────
    public AppStoreTransactionInfo getTransaction(String transactionId) {
        String url = requestUrl + "/inApps/v1/transactions/" + transactionId;
        log.info("调用 Apple API: {}", url);  // ← 加这行，确认 URL 以 https:// 开头

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(generateJwt());
            ResponseEntity<Map> resp = restTemplate.exchange(
                    url, HttpMethod.GET, new HttpEntity<>(headers), Map.class);
            log.info("Apple API 验证单笔交易响应: {}", JSONObject.toJSONString(resp));

            String signedTx = (String) resp.getBody().get("signedTransactionInfo");
            return decodeJws(signedTx, AppStoreTransactionInfo.class);
        } catch (HttpClientErrorException e) {
            log.error("Apple API 请求失败: {} {}", e.getStatusCode(), e.getResponseBodyAsString());
            throw new RuntimeException("Apple 交易验证失败: " + e.getStatusCode());
        } catch (Exception e) {
            log.error("Apple 交易验证异常", e);
            throw new RuntimeException("Apple 交易验证异常: " + e.getMessage());
        }
    }

    // ──────────────────────────────────────────────────────────
    // 查询订阅状态（用于 Server Notifications 处理 / 主动查询）
    // GET /inApps/v1/subscriptions/{originalTransactionId}
    // ──────────────────────────────────────────────────────────
    public List<AppStoreTransactionInfo> getSubscriptionStatuses(String originalTransactionId) {
        String url = requestUrl + "/inApps/v1/subscriptions/" + originalTransactionId;
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(generateJwt());
            ResponseEntity<Map> resp = restTemplate.exchange(
                    url, HttpMethod.GET, new HttpEntity<>(headers), Map.class);

            List<Map<String, Object>> data = (List<Map<String, Object>>) resp.getBody().get("data");
            List<AppStoreTransactionInfo> result = new ArrayList<>();
            if (data != null) {
                for (Map<String, Object> group : data) {
                    List<Map<String, Object>> lastTxList =
                            (List<Map<String, Object>>) group.get("lastTransactions");
                    if (lastTxList != null) {
                        for (Map<String, Object> item : lastTxList) {
                            String signedTx = (String) item.get("signedTransactionInfo");
                            if (signedTx != null) {
                                result.add(decodeJws(signedTx, AppStoreTransactionInfo.class));
                            }
                        }
                    }
                }
            }
            return result;
        } catch (Exception e) {
            log.error("查询订阅状态异常", e);
            throw new RuntimeException("查询订阅状态失败: " + e.getMessage());
        }
    }

    // ──────────────────────────────────────────────────────────
    // 解码 Apple 返回的 JWS（不验签，读取 payload）
    // 如需验签：用 header 的 x5c 证书链 + Apple Root CA 做 ECDSA 验证
    // ──────────────────────────────────────────────────────────
    public <T> T decodeJws(String jws, Class<T> clazz) {
        try {
            String[] parts = jws.split("\\.");
            byte[] payload = Base64.getUrlDecoder().decode(parts[1]);
            return objectMapper.readValue(payload, clazz);
        } catch (Exception e) {
            log.error("JWS 解码失败", e);
            throw new RuntimeException("JWS 解码失败");
        }
    }

    /**
     * 解码 Apple JWS（JWT 格式）payload，无需验签（已通过 HTTPS 信任 Apple）
     */
    private Map<String, Object> decodeJwsPayload(String jws) {
        try {
            String[] parts = jws.split("\\.");
            if (parts.length < 2) {
                throw new RuntimeException("无效的 JWS 格式");
            }
            byte[] payloadBytes = Base64.getUrlDecoder().decode(parts[1]);
            return new ObjectMapper()
                    .readValue(payloadBytes, Map.class);
        } catch (Exception e) {
            throw new RuntimeException("解码 Apple JWS payload 失败", e);
        }
    }

    private AppStoreTransactionInfo mapToTransactionInfo(Map<String, Object> p) {
        AppStoreTransactionInfo info = new AppStoreTransactionInfo();
        info.setTransactionId(String.valueOf(p.getOrDefault("transactionId", "")));
        info.setOriginalTransactionId(String.valueOf(p.getOrDefault("originalTransactionId", "")));
        info.setProductId(String.valueOf(p.getOrDefault("productId", "")));
        info.setBundleId(String.valueOf(p.getOrDefault("bundleId", "")));
        info.setType(String.valueOf(p.getOrDefault("type", "")));
        info.setEnvironment(String.valueOf(p.getOrDefault("environment", "")));
        Object expiresMs = p.get("expiresDate");
        if (expiresMs != null) {
            info.setExpiresDate(Long.parseLong(String.valueOf(expiresMs)));
        }
        return info;
    }
//
//    private AppStoreTransactionInfo mapToTransactionInfo(Map<String, Object> payload) {
//        AppStoreTransactionInfo info = new AppStoreTransactionInfo();
//        info.setTransactionId(String.valueOf(payload.get("transactionId")));
//        info.setOriginalTransactionId(String.valueOf(payload.get("originalTransactionId")));
//        info.setProductId(String.valueOf(payload.get("productId")));
//        info.setBundleId(String.valueOf(payload.get("bundleId")));
//        info.setType(String.valueOf(payload.get("type")));
//        Object expiresMs = payload.get("expiresDate");
//        if (expiresMs != null) {
//            info.setExpiresDate(Long.parseLong(String.valueOf(expiresMs)));
//        }
//        return info;
//    }

}
