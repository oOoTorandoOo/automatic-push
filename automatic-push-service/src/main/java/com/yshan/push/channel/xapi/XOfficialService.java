package com.yshan.push.channel.xapi;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yshan.common.core.constant.SecurityConstants;
import com.yshan.common.core.util.R;
import com.yshan.external.dto.TokenDTO;
import com.yshan.external.dto.TwitterPostDto;
import com.yshan.external.dto.TwitterUserDto;
import com.yshan.external.feign.RemoteTwitterService;
import com.yshan.external.param.TwitterBaseParam;
import com.yshan.external.param.TwitterPostParam;
import com.yshan.external.param.TwitterTokenParam;
import com.yshan.push.channel.*;
import com.yshan.push.constants.AppErrorCodes;
import com.yshan.push.constants.PlatformCodes;
import com.yshan.push.constants.PushBizConstants;
import com.yshan.push.constants.RedisConstants;
import com.yshan.push.entity.ChannelAccount;
import com.yshan.push.entity.ChannelPlatform;
import com.yshan.push.enums.ChannelTypeEnum;
import com.yshan.push.exception.AppBizException;
import com.yshan.push.service.ChannelAccountService;
import com.yshan.push.service.ChannelPlatformService;
import com.yshan.push.service.RedisService;
import com.yshan.push.service.app.AppUserContext;
import com.yshan.push.utils.ExternalDtoJson;
import com.yshan.push.vo.OAuthStartVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * X 官方 API 客户端骨架。有可用访问令牌时才真正调用，否则返回未配置/失败，绝不伪造成功。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class XOfficialService implements ChannelService {

    private static final String DEFAULT_ENDPOINT = "https://api.x.com/2/tweets";
    private static final long STATE_TTL_MINUTES = 10L;

    private final ChannelTokenCipher tokenCipher;
    private final RemoteTwitterService remoteTwitterService;

    @Value("${push.publish.x.enabled:true}")
    private boolean enabled;

    @Value("${push.productionMode:false}")
    private boolean productionMode;

    @Value("${push.publish.x.endpoint:https://api.x.com/2/tweets}")
    private String endpoint;

    private static final SecureRandom RANDOM = new SecureRandom();

    private final AppUserContext appUserContext;
    private final ChannelPlatformService channelPlatformService;
    private final ChannelAccountService channelAccountService;
    private final BindProperties bindProperties;
    private final ChannelTokenCipher secretCipher;
    private final RedisService redisService;


    public String newState() {
        return randomBase64(24);
    }

    public String newCodeVerifier() {
        return randomBase64(32);
    }

    @Override
    public String platformCode() {
        return ChannelTypeEnum.CHANNEL_X.getCode().toLowerCase();
    }

    @Override
    public OAuthStartVO startAuthorize(String platformCode, Integer userId) {
        String code = PlatformCodes.apiCode(platformCode);
        ChannelPlatform platform = channelPlatformService.requirePlatform(code);
        PlatformAppCredentials cred = bindProperties.credentials(code, userId);
        if (!cred.ready()) {
            throw new AppBizException(AppErrorCodes.BIND_OAUTH_NOT_CONFIGURED,
                    "尚未配置该平台的官方应用凭证，无法启动授权。请配置 push.bind." + code + ".client-id 与 push.bind." + code + ".client-secret");
        }
        if (!secretCipher.isConfigured()) {
            throw new AppBizException(AppErrorCodes.BIND_CIPHER_MISSING,
                    "服务器未配置 push.channel.token-aes-key，无法加密保存授权令牌");
        }
        String state = newState();
        String verifier = Integer.valueOf(1).equals(platform.getPkceRequired())
                ? newCodeVerifier() : "";
        OAuthStatePayload payload = new OAuthStatePayload();
        payload.setUserId(appUserContext.userId());
        payload.setTenantId(appUserContext.tenantId());
        payload.setPlatformCode(code);
        payload.setCodeVerifier(verifier);
        payload.setRedirectUri(cred.getCallbackUrl());
        redisService.set(RedisConstants.PUSH_OAUTH_STATE + state, JSON.toJSONString(payload),
                STATE_TTL_MINUTES, TimeUnit.MINUTES);
        String authorizeUrl = buildAuthorizeUrl(platform, cred, state, verifier);
        OAuthStartVO vo = new OAuthStartVO();
        vo.setPlatformCode(code);
        vo.setAuthUrl(authorizeUrl);
        vo.setAuthorizeUrl(authorizeUrl);
        vo.setCallbackUrl(cred.getCallbackUrl());
        vo.setState(state);
        log.info("OAuth info: {}", JSONUtil.toJsonStr(vo));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String handleCallback(String platformCode, Integer userId, String code, String state, String error, String errorDescription) {
        String platform = PlatformCodes.apiCode(platformCode);
        if (StringUtils.isNotBlank(error)) {
            String detail = StringUtils.isBlank(errorDescription) ? error : error + "：" + errorDescription;
            return html("绑定未完成", "官方授权未成功：" + detail);
        }
        if(userId == null && userId <= 0) {
            return html("绑定失败", "OAuth callback地址配置失败，缺少用户ID");
        }
        if (StringUtils.isBlank(state)) {
            return html("绑定失败", "缺少 OAuth state，无法校验授权来源");
        }
        String redisKey = RedisConstants.PUSH_OAUTH_STATE + state;
        Object cached = redisService.get(redisKey);
        redisService.delete(redisKey);
        if (cached == null) {
            return html("绑定失败", "授权状态已失效或无效，请回到 App 重新发起绑定");
        }
        OAuthStatePayload payload;
        try {
            payload = JSON.parseObject(String.valueOf(cached), OAuthStatePayload.class);
        } catch (Exception e) {
            return html("绑定失败", "授权状态无法解析，请重新发起绑定");
        }
        if (payload == null || !PlatformCodes.same(platform, payload.getPlatformCode())) {
            return html("绑定失败", "授权状态与平台不匹配");
        }
        if (StringUtils.isBlank(code)) {
            return html("绑定失败", "官方未返回授权码");
        }
        ChannelPlatform catalog = channelPlatformService.requirePlatform(platform);
        PlatformAppCredentials cred = bindProperties.credentials(platform, userId);
        if (!cred.ready()) {
            return html("绑定失败", "平台应用凭证缺失，无法换取令牌");
        }
        if (!secretCipher.isConfigured()) {
            return html("绑定失败", "服务器未配置令牌加密密钥，无法保存绑定");
        }
        OAuthTokenResult token = getOauthToken(catalog, cred, code,
                payload.getCodeVerifier(), payload.getRedirectUri());

        if (token == null || !token.isSuccess() || StringUtils.isBlank(token.getAccessToken())) {
            String msg = token == null || StringUtils.isBlank(token.getErrorMessage())
                    ? "官方换票失败" : token.getErrorMessage();
            return html("绑定失败", msg);
        }
        log.info("-------X OAuthTokenResult: {}", JSONUtil.toJsonStr(token));
        channelAccountService.saveAccount(payload, catalog, token);
        String name = StringUtils.defaultIfBlank(token.getPlatformUsername(), catalog.getPlatformName());
        return html("绑定成功", "已绑定 " + name + "，请返回 App 继续发布。本次授权未在页面展示令牌。");
    }

    @Override
    public OAuthTokenResult getOauthToken(ChannelPlatform platform, PlatformAppCredentials cred,
                                     String code, String codeVerifier, String redirectUri) {
        if (StringUtils.isBlank(platform.getTokenUrl())) {
            return OAuthTokenResult.fail("该平台未配置官方换票地址");
        }

        try {
            TwitterTokenParam twitterTokenDTO = new TwitterTokenParam();
            twitterTokenDTO.setCode(code);
            twitterTokenDTO.setClientId(cred.getClientId());
            twitterTokenDTO.setCodeVerifier(codeVerifier);
            twitterTokenDTO.setRedirectUri(redirectUri);
            twitterTokenDTO.setClientSecret(cred.getClientSecret());
            if(!productionMode) {//测试环境走代理模式
                twitterTokenDTO.setIsProxy(true);
            }

            R result = remoteTwitterService.getAccessToken(twitterTokenDTO, SecurityConstants.FROM_IN);
            if(result.getCode() != 0) {
                log.info("调用x api 获取access token失败：{}", result.getMsg());
                return OAuthTokenResult.fail("该平台未配置官方换票地址");
            }
            TokenDTO tokenDTO = ExternalDtoJson.convert(result.getData(), TokenDTO.class);

            if(tokenDTO == null || StringUtils.isBlank(tokenDTO.getAccessToken())) {
                log.info("调用x api 获取access token失败, {}, tokenDTO未空", result.getMsg());
                return OAuthTokenResult.fail("官方换票失败，请稍后重试");
            }
            OAuthTokenResult tokenResult = new OAuthTokenResult();
            tokenResult.setSuccess(true);
            tokenResult.setAccessToken(tokenDTO.getAccessToken());
            tokenResult.setRefreshToken(tokenDTO.getRefreshToken());
            tokenResult.setScope(tokenDTO.getScope());
            Integer expires = tokenDTO.getExpiresIn();
            if (expires != null && expires > 0) {
                tokenResult.setExpireTime(LocalDateTime.now().plusSeconds(expires.intValue()));
            }

            /**
             * 调用x 读取用户接口，获取用户信息
             */
            fillProfile(platform, cred.getClientId(), tokenDTO.getAccessToken(), tokenResult);
            return tokenResult;

        } catch (Exception e) {
            e.printStackTrace();
            log.info("OAuth token exchange failed for platform {}: {}", platform.getPlatformCode(), e.getClass().getSimpleName());
            return OAuthTokenResult.fail("官方换票失败，请稍后重试");

        }
    }

    @Override
    public OfficialPublishResult publish(ChannelAccount account, String title, String body, boolean isPublic) {
        if (!enabled) {
            return OfficialPublishResult.fail("X_NOT_ENABLED",
                    "X 官方发布未启用，请配置 push.publish.x.enabled 并完成账号授权",
                    null, false);
        }
        if (account == null || StringUtils.isBlank(account.getAccessTokenEnc())) {
            return OfficialPublishResult.fail("X_TOKEN_MISSING",
                    "未绑定 X 账号或访问令牌为空，无法调用官方 API",
                    null, false);
        }
        String accessToken = tokenCipher.decrypt(account.getAccessTokenEnc());
        if (StringUtils.isBlank(accessToken)) {
            return OfficialPublishResult.fail("X_TOKEN_DECRYPT_FAILED",
                    "无法解密 X 访问令牌，请检查 push.channel.token-aes-key 与授权数据",
                    null, false);
        }
        //发送x帖文，不要带标题
        String text = body;
//        String text = buildText(title, body);
        if (StringUtils.isBlank(text)) {
            return OfficialPublishResult.fail("X_EMPTY_TEXT", "发布正文为空", null, true);
        }
        if (text.length() > 280) {
            return OfficialPublishResult.fail("X_TEXT_TOO_LONG",
                    "正文超过 X 官方 280 字符限制，请缩短后再试",
                    null, true);
        }

        try {
            TwitterPostParam twitterPostDTO = new TwitterPostParam();
            twitterPostDTO.setContent(text);
            twitterPostDTO.setClientId(account.getClientId());
            twitterPostDTO.setAccessToken(accessToken);
            if(!productionMode) {//测试环境走代理模式
                twitterPostDTO.setIsProxy(true);
            }
            log.info("调用X api 发送帖子，请求参数：{}", JSONObject.toJSONString(twitterPostDTO));
            R result = remoteTwitterService.postsCreate(twitterPostDTO, SecurityConstants.FROM_IN);
            log.info("调用X api 发送帖子，返回报文：{}", JSONObject.toJSONString(result));
            if(result.getCode() == 1) {
                return OfficialPublishResult.fail("X_API_ERROR",
                        result.getMsg(),
                        null, true);
            }
            TwitterPostDto postDto = ExternalDtoJson.convert(result.getData(), TwitterPostDto.class);
            if(postDto != null) {
                String postId = postDto.getPostId();
                String postUrl = StringUtils.isNotBlank(account.getPlatformUsername()) && StringUtils.isNotBlank(postId)
                        ? "https://x.com/" + account.getPlatformUsername() + "/status/" + postId
                        : postId;
                return OfficialPublishResult.ok(postId, postUrl, null);
            }

            return OfficialPublishResult.fail("X_API_ERROR", "发帖失败，请稍后再试", null, true);


//            String respBody = result.getData().toString();
//            JSONObject json = StringUtils.isBlank(respBody) ? new JSONObject() : JSON.parseObject(respBody);
//            if (json.getJSONObject("data") != null) {
//                JSONObject data = json.getJSONObject("data");
//                String postId = data.getString("id");
//                String postUrl = StringUtils.isNotBlank(account.getPlatformUsername()) && StringUtils.isNotBlank(postId)
//                        ? "https://x.com/" + account.getPlatformUsername() + "/status/" + postId
//                        : postId;
//                return OfficialPublishResult.ok(postId, postUrl, truncate(respBody));
//            }

//            String err = extractError(json, result.getCode(), respBody);
//            return OfficialPublishResult.fail("X_API_ERROR", err, truncate(respBody), true);


        } catch (Exception e) {
            log.info("调用 X 官方 API 失败: {}", e.getMessage());
            return OfficialPublishResult.fail("X_API_EXCEPTION", "调用 X 官方 API 异常: " + e.getMessage(), null, true);
        }


//        JSONObject payload = new JSONObject();
//        payload.put("text", text);
//        String url = StringUtils.defaultIfBlank(endpoint, DEFAULT_ENDPOINT);
//        try {
//
//            HttpResponse response = HttpRequest.post(url)
//                    .header("Authorization", "Bearer " + accessToken)
//                    .header("Content-Type", "application/json")
//                    .body(payload.toJSONString())
//                    .timeout(15000)
//                    .execute();
//            String respBody = response.body();
//            JSONObject json = StringUtils.isBlank(respBody) ? new JSONObject() : JSON.parseObject(respBody);
//            if (response.isOk() && json.getJSONObject("data") != null) {
//                JSONObject data = json.getJSONObject("data");
//                String postId = data.getString("id");
//                String postUrl = StringUtils.isNotBlank(account.getPlatformUsername()) && StringUtils.isNotBlank(postId)
//                        ? "https://x.com/" + account.getPlatformUsername() + "/status/" + postId
//                        : postId;
//                return OfficialPublishResult.ok(postId, postUrl, truncate(respBody));
//            }
//
//            String err = extractError(json, response.getStatus(), respBody);
//            return OfficialPublishResult.fail("X_API_ERROR", err, truncate(respBody), true);
//        } catch (Exception e) {
//            log.warn("调用 X 官方 API 失败: {}", e.getMessage());
//            return OfficialPublishResult.fail("X_API_EXCEPTION", "调用 X 官方 API 异常: " + e.getMessage(), null, true);
//        }
    }

    @Override
    public String buildAuthorizeUrl(ChannelPlatform platform, PlatformAppCredentials cred,
                                    String state, String codeVerifier) {
        Map<String, String> params = new LinkedHashMap<String, String>();
        boolean douyin = PushBizConstants.PLATFORM_DOUYIN.equals(platform.getPlatformCode());
        if (douyin) {
            params.put("client_key", cred.getClientId());
        } else {
            params.put("client_id", cred.getClientId());
        }
        params.put("response_type", "code");
        params.put("redirect_uri", cred.getCallbackUrl());
        params.put("state", state);
        if (StringUtils.isNotBlank(platform.getScope())) {
            params.put("scope", platform.getScope());
        }
        if (Integer.valueOf(1).equals(platform.getPkceRequired()) && StringUtils.isNotBlank(codeVerifier)) {
            params.put("code_challenge", codeChallengeS256(codeVerifier));
            params.put("code_challenge_method", "S256");
        }
        return appendQuery(platform.getAuthorizeUrl(), params);
    }

    private void fillProfile(ChannelPlatform platform, String clientId, String accessToken, OAuthTokenResult result) {
        try {

            /**
             * feign调用
             */
            TwitterBaseParam twitterBaseDTO = new TwitterBaseParam();
            twitterBaseDTO.setClientId(clientId);
            twitterBaseDTO.setAccessToken(accessToken);
            if(!productionMode) {//测试环境走代理模式
                twitterBaseDTO.setIsProxy(true);
            }
            R relust = remoteTwitterService.getUserProfile(twitterBaseDTO, SecurityConstants.FROM_IN);
            //接口返回结果：{"data":{"id":"1123581875677581313","name":"杨柳枝","profile_image_url":"https://pbs.twimg.com/profile_images/1181966735391387649/lLrTOshN_normal.jpg","username":"Tornado65211722"}}
            log.info("X API 访问用户profile 返回报文：{}", JSONObject.toJSONString(relust));

            if(relust.getCode() != 0 || relust.getData() == null) {
                log.info("X users/me HTTP 接口请求失败：{}，", relust.getMsg());
                return;
            }
            TwitterUserDto userDto = ExternalDtoJson.convert(relust.getData(), TwitterUserDto.class);
            if(userDto != null) {
                result.setPlatformUserId(userDto.getUserId());
                result.setPlatformUsername(userDto.getUsername());
                result.setPlatformNickname(userDto.getNickname());
                result.setAvatarUrl(userDto.getAvatarUrl());
            }

        } catch (Exception e) {
            e.printStackTrace();
            log.info("读取平台用户资料失败，platform={}，绑定仍以令牌为准，失败异常：{}", platform.getPlatformCode(), e.getMessage());
        }
    }

    public String codeChallengeS256(String verifier) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(verifier.getBytes(StandardCharsets.US_ASCII));
            return base64Url(hashed);
        } catch (Exception e) {
            throw new IllegalStateException("无法计算 PKCE challenge");
        }
    }

    private String buildText(String title, String body) {
        String text = StringUtils.defaultString(body);
        if (StringUtils.isNotBlank(title) && !text.startsWith(title)) {
            text = StringUtils.isBlank(text) ? title : title + "\n" + text;
        }
        return text.trim();
    }

    private String extractError(JSONObject json, int status) {
        if (json == null) {
            return "官方换票失败，HTTP " + status;
        }
        String msg = first(json, "error_description", "error_message", "message", "error");
        JSONObject error = json.getJSONObject("error");
        if (StringUtils.isBlank(msg) && error != null) {
            msg = first(error, "message", "error_description");
        }
        JSONObject data = json.getJSONObject("data");
        if (StringUtils.isBlank(msg) && data != null) {
            msg = first(data, "description", "message", "error_code");
        }
        if (StringUtils.isBlank(msg)) {
            return "官方换票失败，HTTP " + status;
        }
        return "官方换票失败：" + msg;
    }


    private String extractError(JSONObject json, int status, String raw) {
        if (json != null && json.get("detail") != null) {
            return json.getString("detail");
        }
        if (json != null && json.getJSONObject("error") != null) {
            return json.getJSONObject("error").getString("message");
        }
        if (json != null && json.getJSONArray("errors") != null && !json.getJSONArray("errors").isEmpty()) {
            return json.getJSONArray("errors").getJSONObject(0).getString("message");
        }
        return "X API HTTP " + status + (StringUtils.isBlank(raw) ? "" : (": " + truncate(raw)));
    }

    private String truncate(String text) {
        if (text == null) {
            return null;
        }
        return text.length() > 1000 ? text.substring(0, 1000) : text;
    }

    private String first(JSONObject json, String... keys) {
        if (json == null) {
            return null;
        }
        for (String key : keys) {
            String value = json.getString(key);
            if (StringUtils.isNotBlank(value)) {
                return value;
            }
        }
        return null;
    }

    private String appendQuery(String base, Map<String, String> params) {
        String url = StringUtils.defaultString(base).trim();
        StringBuilder sb = new StringBuilder(url);
        boolean first = !url.contains("?");
        if (url.endsWith("?") || url.endsWith("&")) {
            first = false;
        }
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (entry.getValue() == null) {
                continue;
            }
            sb.append(first ? "?" : "&");
            first = false;
            sb.append(urlEncode(entry.getKey())).append("=").append(urlEncode(entry.getValue()));
        }
        return sb.toString();
    }

    private String urlEncode(String value) {
        try {
            return java.net.URLEncoder.encode(value, "UTF-8").replace("+", "%20");
        } catch (Exception e) {
            return value;
        }
    }

    private String randomBase64(int bytes) {
        byte[] buf = new byte[bytes];
        RANDOM.nextBytes(buf);
        return base64Url(buf);
    }

    private String base64Url(byte[] data) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(data);
    }

    private String html(String title, String message) {
        String safeTitle = escape(title);
        String safeMsg = escape(message);
        return "<!DOCTYPE html><html lang=\"zh-CN\"><head><meta charset=\"UTF-8\"><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">"
                + "<title>" + safeTitle + "</title></head><body style=\"font-family:sans-serif;padding:24px;line-height:1.6\">"
                + "<h2>" + safeTitle + "</h2><p>" + safeMsg + "</p></body></html>";
    }

    private String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    public static void main(String[] args) {
        String a = "{\"data\":{\"id\":\"1123581875677581313\",\"name\":\"杨柳枝\",\"profile_image_url\":\"https://pbs.twimg.com/profile_images/1181966735391387649/lLrTOshN_normal.jpg\",\"username\":\"Tornado65211722\"}}";
        JSONObject json = JSON.parseObject(a);
        log.info("X API 访问用户profile 返回报文：{}", json.toJSONString());
        JSONObject data = json == null ? null : json.getJSONObject("data");
        log.info("data.getUidL:{}", data.getString("id"));

    }

}
