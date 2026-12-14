package com.yshan.push.service.auth;

import com.alibaba.fastjson.JSONObject;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yshan.common.core.util.R;
import com.yshan.push.dto.apple.AppleUserClaims;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigInteger;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.RSAPublicKeySpec;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class AppleService {

    private static final String APPLE_JWKS_URL = "https://appleid.apple.com/auth/keys";
    private final ObjectMapper objectMapper = new ObjectMapper();
    // 简单缓存，生产环境建议使用Caffeine等更可靠的本地缓存
    private Map<String, RSAPublicKey> publicKeyCache = new HashMap<>();


    private static final String APPLE_KEYS_URL = "https://appleid.apple.com/auth/keys";
    private static final String APPLE_ISSUER = "https://appleid.apple.com";
    // 你的 App Bundle ID，必须与 manifest.json 中一致
    private static final String BUNDLE_ID = "net.yshan.signalhive";

    @Autowired
    private RestTemplate restTemplate;

    /**
     * 验证 Apple identityToken，返回 Apple 用户唯一 ID（sub claim）
     */
    public R verifyAndGetAppleUserId(String identityToken) {
        try {
            // 1. 从苹果获取公钥列表
            Map<String, Object> jwksResponse = restTemplate.getForObject(APPLE_KEYS_URL, Map.class);
            List<Map<String, String>> keys = (List<Map<String, String>>) jwksResponse.get("keys");

            // 2. 解析 JWT Header，找到对应的公钥 kid
            String[] parts = identityToken.split("\\.");
            String headerJson = new String(Base64.getUrlDecoder().decode(parts[0]));
            Map<String, String> header = new ObjectMapper().readValue(headerJson, Map.class);
            String kid = header.get("kid");

            Map<String, String> matchedKey = keys.stream()
                    .filter(k -> kid.equals(k.get("kid")))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Apple public key not found"));

            // 3. 构建 RSA 公钥
            BigInteger modulus = new BigInteger(1, Base64.getUrlDecoder().decode(matchedKey.get("n")));
            BigInteger exponent = new BigInteger(1, Base64.getUrlDecoder().decode(matchedKey.get("e")));
            RSAPublicKeySpec spec = new RSAPublicKeySpec(modulus, exponent);
            PublicKey publicKey = KeyFactory.getInstance("RSA").generatePublic(spec);

            // 4. 验证 JWT 签名、有效期、iss、aud
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(publicKey)
                    .requireIssuer(APPLE_ISSUER)
                    .requireAudience(BUNDLE_ID)
                    .build()
                    .parseClaimsJws(identityToken)
                    .getBody();

            log.info("Apple token 验证成功，claims: " + JSONObject.toJSONString(claims));
            return R.ok(claims.getSubject()); // sub = Apple User ID

        } catch (ExpiredJwtException e) {
            log.info("Apple token 已过期: " + e.getMessage());
            return R.failed("Apple token 已过期");
        } catch (Exception e) {
            log.info("Apple token 验证失败: " + e.getMessage(), e);
            return R.failed("Apple token 验证失败: " + e.getMessage());
        }
    }

    /**
     * 验证 identityToken 并提取用户信息
     * @param identityToken 前端传过来的 JWT
     * @param clientId 你的 App Bundle ID
     * @return 包含用户 sub (userId) 和 email 的 Claims 对象
     */
    public AppleUserClaims verifyAndGetClaims(String identityToken, String clientId) throws Exception {
        // 1. 解析 JWT 头部，获取 Key ID (kid)
        DecodedJWT unverifiedJwt = JWT.decode(identityToken);
        String keyId = unverifiedJwt.getKeyId();

        // 2. 根据 kid 获取对应的 RSA 公钥
        RSAPublicKey publicKey = getPublicKey(keyId);

        // 3. 使用公钥验证 JWT，并校验关键 Claims
        Algorithm algorithm = Algorithm.RSA256(publicKey, null);
        try {
            DecodedJWT verifiedJwt = JWT.require(algorithm)
                    .withIssuer("https://appleid.apple.com") // 校验签发者
                    .withAudience(clientId) // 校验受众是否为你的 Bundle ID
                    .build()
                    .verify(identityToken);

            // 4. 提取用户信息
            String userId = verifiedJwt.getSubject(); // 稳定唯一标识，核心字段
            String email = verifiedJwt.getClaim("email").asString();
            Boolean emailVerified = verifiedJwt.getClaim("email_verified").asBoolean();
            AppleUserClaims claims = new AppleUserClaims();
            claims.setUserId(userId);
            claims.setEmail(email);
            claims.setEmailVerified(emailVerified != null && emailVerified);
            return claims;
        } catch (JWTVerificationException e) {
            throw new SecurityException("Apple ID Token 验证失败: " + e.getMessage(), e);
        }
    }

    /**
     * 获取或刷新 Apple 公钥
     */
    private RSAPublicKey getPublicKey(String keyId) throws Exception {
        // 从缓存中获取
        if (publicKeyCache.containsKey(keyId)) {
            return publicKeyCache.get(keyId);
        }

        // 缓存未命中，从 Apple 获取最新的公钥列表
        Map<String, RSAPublicKey> keys = fetchApplePublicKeys();
        if (!keys.containsKey(keyId)) {
            throw new IllegalArgumentException("未找到与 keyId 匹配的 Apple 公钥: " + keyId);
        }
        publicKeyCache = keys; // 更新缓存
        return keys.get(keyId);
    }

    /**
     * 从 Apple 的 JWKS 端点获取公钥列表
     */
    private Map<String, RSAPublicKey> fetchApplePublicKeys() throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(APPLE_KEYS_URL).openConnection();
        connection.setRequestMethod("GET");
        Map<String, RSAPublicKey> keys = new HashMap<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()))) {
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            JsonNode root = objectMapper.readTree(response.toString());
            JsonNode keysArray = root.get("keys");
            for (JsonNode keyNode : keysArray) {
                String kid = keyNode.get("kid").asText();
                String n = keyNode.get("n").asText();
                String e = keyNode.get("e").asText();
                RSAPublicKey publicKey = createPublicKey(n, e);
                keys.put(kid, publicKey);
            }
        }
        return keys;
    }

    /**
     * 根据 Base64Url 编码的 n 和 e 构造 RSA 公钥
     */
    private RSAPublicKey createPublicKey(String nBase64, String eBase64) throws Exception {
        byte[] nBytes = Base64.getUrlDecoder().decode(nBase64);
        byte[] eBytes = Base64.getUrlDecoder().decode(eBase64);
        BigInteger modulus = new BigInteger(1, nBytes);
        BigInteger exponent = new BigInteger(1, eBytes);
        RSAPublicKeySpec spec = new RSAPublicKeySpec(modulus, exponent);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        return (RSAPublicKey) keyFactory.generatePublic(spec);
    }



}
