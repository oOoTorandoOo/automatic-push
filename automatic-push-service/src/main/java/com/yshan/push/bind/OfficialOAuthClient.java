//package com.yshan.push.bind;
//
//import cn.hutool.http.HttpRequest;
//import cn.hutool.http.HttpResponse;
//import cn.hutool.json.JSONUtil;
//import com.alibaba.fastjson.JSON;
//import com.alibaba.fastjson.JSONObject;
//import com.yshan.push.constants.PushBizConstants;
//import com.yshan.push.entity.ChannelPlatform;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.lang3.StringUtils;
//import org.springframework.stereotype.Component;
//
//import java.nio.charset.StandardCharsets;
//import java.security.MessageDigest;
//import java.security.SecureRandom;
//import java.time.LocalDateTime;
//import java.util.Base64;
//import java.util.LinkedHashMap;
//import java.util.Map;
//
///**
// * 官方 OAuth 授权 URL 与回调换票。不伪装成功，不把密钥写入日志。
// */
//@Slf4j
//@Component
//public class OfficialOAuthClient {
//
//    private static final SecureRandom RANDOM = new SecureRandom();
//
//    public String newState() {
//        return randomBase64(24);
//    }
//
//    public String newCodeVerifier() {
//        return randomBase64(32);
//    }
//
//    public String codeChallengeS256(String verifier) {
//        try {
//            MessageDigest digest = MessageDigest.getInstance("SHA-256");
//            byte[] hashed = digest.digest(verifier.getBytes(StandardCharsets.US_ASCII));
//            return base64Url(hashed);
//        } catch (Exception e) {
//            throw new IllegalStateException("无法计算 PKCE challenge");
//        }
//    }
//
//    public String buildAuthorizeUrl(ChannelPlatform platform, PlatformAppCredentials cred,
//                                    String state, String codeVerifier) {
//        Map<String, String> params = new LinkedHashMap<String, String>();
//        boolean douyin = PushBizConstants.PLATFORM_DOUYIN.equals(platform.getPlatformCode());
//        if (douyin) {
//            params.put("client_key", cred.getClientId());
//        } else {
//            params.put("client_id", cred.getClientId());
//        }
//        params.put("response_type", "code");
//        params.put("redirect_uri", cred.getCallbackUrl());
//        params.put("state", state);
//        if (StringUtils.isNotBlank(platform.getScope())) {
//            params.put("scope", platform.getScope());
//        }
//        if (Integer.valueOf(1).equals(platform.getPkceRequired()) && StringUtils.isNotBlank(codeVerifier)) {
//            params.put("code_challenge", codeChallengeS256(codeVerifier));
//            params.put("code_challenge_method", "S256");
//        }
//        return appendQuery(platform.getAuthorizeUrl(), params);
//    }
//
//    public OAuthTokenResult exchange(ChannelPlatform platform, PlatformAppCredentials cred,
//                                     String code, String codeVerifier, String redirectUri) {
//        if (StringUtils.isBlank(platform.getTokenUrl())) {
//            return OAuthTokenResult.fail("该平台未配置官方换票地址");
//        }
//        Map<String, Object> form = new LinkedHashMap<String, Object>();
//        form.put("grant_type", "authorization_code");
//        form.put("code", code);
//        form.put("redirect_uri", redirectUri);
//        boolean douyin = PushBizConstants.PLATFORM_DOUYIN.equals(platform.getPlatformCode());
//        if (douyin) {
//            form.put("client_key", cred.getClientId());
//            form.put("client_secret", cred.getClientSecret());
//        } else if (PushBizConstants.PLATFORM_X.equals(platform.getPlatformCode())) {
//            form.put("client_id", cred.getClientId());
//            if (StringUtils.isNotBlank(codeVerifier)) {
//                form.put("code_verifier", codeVerifier);
//            }
//        } else {
//            form.put("client_id", cred.getClientId());
//            form.put("client_secret", cred.getClientSecret());
//            if (StringUtils.isNotBlank(codeVerifier)) {
//                form.put("code_verifier", codeVerifier);
//            }
//        }
//        try {
//            HttpRequest request = HttpRequest.post(platform.getTokenUrl())
//                    .header("Accept", "application/json")
//                    .timeout(20000)
//                    .form(form);
//            if (PushBizConstants.PLATFORM_X.equals(platform.getPlatformCode())) {
//                String basic = cred.getClientId() + ":" + cred.getClientSecret();
//                String token = Base64.getEncoder().encodeToString(basic.getBytes(StandardCharsets.UTF_8));
//                request.header("Authorization", "Basic " + token);
//                log.info("X API token：{}", token);
//                /**
//                 * 请求api.x.com需要走yctp-external-interface服务的feign接口
//                 */
//            }
//            log.info("API 获取AccessToken接口，请求URL: {}, 请求报文：{}", platform.getTokenUrl(), JSONUtil.toJsonStr(form));
//            HttpResponse response = request.execute();
//            String body = response.body();
//            JSONObject json = StringUtils.isBlank(body) ? new JSONObject() : JSON.parseObject(body);
//            log.info("X API 获取AccessToken接口，返回报文：{}", json.toJSONString());
//            if (!response.isOk()) {
//                log.info("OAuth token HTTP {} for platform {}", response.getStatus(), platform.getPlatformCode());
//                return OAuthTokenResult.fail(extractError(json, response.getStatus()));
//            }
//            JSONObject data = json.containsKey("data") && json.get("data") instanceof JSONObject
//                    ? json.getJSONObject("data") : json;
//            String access = first(data, "access_token", "accessToken");
//            if (StringUtils.isBlank(access)) {
//                return OAuthTokenResult.fail(extractError(json, response.getStatus()));
//            }
//            OAuthTokenResult result = new OAuthTokenResult();
//            result.setSuccess(true);
//            result.setAccessToken(access);
//            result.setRefreshToken(first(data, "refresh_token", "refreshToken"));
//            result.setScope(first(data, "scope", "scopes"));
//            Integer expires = data.getInteger("expires_in");
//            if (expires == null) {
//                expires = data.getInteger("expiresIn");
//            }
//            if (expires != null && expires > 0) {
//                result.setExpireTime(LocalDateTime.now().plusSeconds(expires.intValue()));
//            }
//            result.setPlatformUserId(first(data, "user_id", "open_id", "openId", "uid"));
//            fillProfile(platform, access, result);
//            return result;
//        } catch (Exception e) {
//            e.printStackTrace();
//            log.warn("OAuth token exchange failed for platform {}: {}", platform.getPlatformCode(), e.getClass().getSimpleName());
//            return OAuthTokenResult.fail("官方换票失败，请稍后重试");
//        }
//    }
//
//    private void fillProfile(ChannelPlatform platform, String accessToken, OAuthTokenResult result) {
//        try {
//            if (PushBizConstants.PLATFORM_X.equals(platform.getPlatformCode())) {
//                HttpResponse response = HttpRequest.get("https://api.x.com/2/users/me?user.fields=profile_image_url,username,name")
//                        .header("Authorization", "Bearer " + accessToken)
//                        .timeout(15000)
//                        .execute();
//                if (!response.isOk()) {
//                    log.info("X users/me HTTP {}，绑定仍以令牌为准", response.getStatus());
//                    return;
//                }
//                JSONObject json = JSON.parseObject(response.body());
//                log.info("X API 访问用户profile 返回报文：{}", json.toJSONString());
//                JSONObject data = json == null ? null : json.getJSONObject("data");
//                if (data != null) {
//                    if (StringUtils.isBlank(result.getPlatformUserId())) {
//                        result.setPlatformUserId(data.getString("id"));
//                    }
//                    String username = data.getString("username");
//                    if (StringUtils.isBlank(username)) {
//                        username = data.getString("name");
//                    }
//                    result.setPlatformUsername(username);
//                    result.setAvatarUrl(data.getString("profile_image_url"));
//                }
//            }
//        } catch (Exception e) {
//            log.warn("读取平台用户资料失败，platform={}，绑定仍以令牌为准", platform.getPlatformCode());
//        }
//    }
//
//    private String extractError(JSONObject json, int status) {
//        if (json == null) {
//            return "官方换票失败，HTTP " + status;
//        }
//        String msg = first(json, "error_description", "error_message", "message", "error");
//        JSONObject error = json.getJSONObject("error");
//        if (StringUtils.isBlank(msg) && error != null) {
//            msg = first(error, "message", "error_description");
//        }
//        JSONObject data = json.getJSONObject("data");
//        if (StringUtils.isBlank(msg) && data != null) {
//            msg = first(data, "description", "message", "error_code");
//        }
//        if (StringUtils.isBlank(msg)) {
//            return "官方换票失败，HTTP " + status;
//        }
//        return "官方换票失败：" + msg;
//    }
//
//    private String first(JSONObject json, String... keys) {
//        if (json == null) {
//            return null;
//        }
//        for (String key : keys) {
//            String value = json.getString(key);
//            if (StringUtils.isNotBlank(value)) {
//                return value;
//            }
//        }
//        return null;
//    }
//
//    private String appendQuery(String base, Map<String, String> params) {
//        String url = StringUtils.defaultString(base).trim();
//        StringBuilder sb = new StringBuilder(url);
//        boolean first = !url.contains("?");
//        if (url.endsWith("?") || url.endsWith("&")) {
//            first = false;
//        }
//        for (Map.Entry<String, String> entry : params.entrySet()) {
//            if (entry.getValue() == null) {
//                continue;
//            }
//            sb.append(first ? "?" : "&");
//            first = false;
//            sb.append(urlEncode(entry.getKey())).append("=").append(urlEncode(entry.getValue()));
//        }
//        return sb.toString();
//    }
//
//    private String urlEncode(String value) {
//        try {
//            return java.net.URLEncoder.encode(value, "UTF-8").replace("+", "%20");
//        } catch (Exception e) {
//            return value;
//        }
//    }
//
//    private String randomBase64(int bytes) {
//        byte[] buf = new byte[bytes];
//        RANDOM.nextBytes(buf);
//        return base64Url(buf);
//    }
//
//    private String base64Url(byte[] data) {
//        return Base64.getUrlEncoder().withoutPadding().encodeToString(data);
//    }
//}
