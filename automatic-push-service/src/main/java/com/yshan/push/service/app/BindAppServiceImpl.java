//package com.yshan.push.service.app;
//
//import cn.hutool.json.JSONUtil;
//import com.alibaba.fastjson.JSON;
//import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
//import com.yshan.push.channel.BindProperties;
//import com.yshan.push.channel.OAuthStatePayload;
//import com.yshan.push.channel.OAuthTokenResult;
//import com.yshan.push.bind.OfficialOAuthClient;
//import com.yshan.push.channel.PlatformAppCredentials;
//import com.yshan.push.constants.AppErrorCodes;
//import com.yshan.push.constants.PlatformCodes;
//import com.yshan.push.constants.PushBizConstants;
//import com.yshan.push.constants.RedisConstants;
//import com.yshan.push.entity.ChannelAccount;
//import com.yshan.push.entity.ChannelPlatform;
//import com.yshan.push.exception.AppBizException;
//import com.yshan.push.channel.ChannelTokenCipher;
//import com.yshan.push.service.ChannelAccountService;
//import com.yshan.push.service.ChannelPlatformService;
//import com.yshan.push.service.RedisService;
//import com.yshan.push.vo.app.OAuthStartVO;
//import com.yshan.push.vo.app.PublishPlatformCatalogVO;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.lang3.StringUtils;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.time.LocalDateTime;
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.concurrent.TimeUnit;
//
//@Slf4j
//@Service
//@RequiredArgsConstructor
//public class BindAppServiceImpl implements BindAppService {
//
//    private static final long STATE_TTL_MINUTES = 10L;
//
//    private final AppUserContext appUserContext;
//    private final ChannelPlatformService channelPlatformService;
//    private final ChannelAccountService channelAccountService;
//    private final BindProperties bindProperties;
//    private final OfficialOAuthClient officialOAuthClient;
//    private final ChannelTokenCipher secretCipher;
//    private final RedisService redisService;
//
//    @Override
//    public List<PublishPlatformCatalogVO> listPlatforms() {
//        Integer tenantId = appUserContext.tenantId();
//        Integer userId = appUserContext.userId();
//        List<ChannelPlatform> platforms = channelPlatformService.list(new LambdaQueryWrapper<ChannelPlatform>()
//                .eq(ChannelPlatform::getDeleteMark, PushBizConstants.NOT_DELETED)
//                .eq(ChannelPlatform::getStatus, 0)
//                .orderByAsc(ChannelPlatform::getSortOrder)
//                .orderByAsc(ChannelPlatform::getId));
//        Map<String, ChannelAccount> bound = loadBindings(tenantId, userId);
//        List<PublishPlatformCatalogVO> result = new ArrayList<PublishPlatformCatalogVO>();
//        for (ChannelPlatform platform : platforms) {
//            String code = PlatformCodes.apiCode(platform.getPlatformCode());
//            PublishPlatformCatalogVO vo = new PublishPlatformCatalogVO();
//            vo.setCode(code);
//            vo.setName(platform.getPlatformName());
//            vo.setPlatformCode(code);
//            vo.setPlatformName(platform.getPlatformName());
//            vo.setOauthConfigured(bindProperties.credentials(code, userId).ready());
//            vo.setAuthUrlPath("/publish/platforms/" + code + "/auth-url");
//            vo.setCallbackPath("/bind/" + code + "/callback");
//            ChannelAccount account = bound.get(code);
//            if (account != null && !Integer.valueOf(PushBizConstants.CHANNEL_UNBOUND).equals(account.getStatus())) {
//                vo.setBound(Boolean.TRUE);
//                vo.setChannelAccountId(account.getId());
//                vo.setPlatformUsername(account.getPlatformUsername());
//                vo.setAvatarUrl(account.getAvatarUrl());
//                vo.setBindStatus(account.getStatus());
//                vo.setBindStatusName(statusName(account.getStatus()));
//                vo.setAuthorizedTime(account.getAuthorizedTime());
//            } else {
//                vo.setBound(Boolean.FALSE);
//            }
//            result.add(vo);
//        }
//        return result;
//    }
//
//    @Override
//    public OAuthStartVO startAuthorize(String platformCode, Integer userId) {
//        String code = PlatformCodes.apiCode(platformCode);
//        ChannelPlatform platform = requirePlatform(code);
//        PlatformAppCredentials cred = bindProperties.credentials(code, userId);
//        if (!cred.ready()) {
//            throw new AppBizException(AppErrorCodes.BIND_OAUTH_NOT_CONFIGURED,
//                    "尚未配置该平台的官方应用凭证，无法启动授权。请配置 push.bind." + code + ".client-id 与 push.bind." + code + ".client-secret");
//        }
//        if (!secretCipher.isConfigured()) {
//            throw new AppBizException(AppErrorCodes.BIND_CIPHER_MISSING,
//                    "服务器未配置 push.channel.token-aes-key，无法加密保存授权令牌");
//        }
//        String state = officialOAuthClient.newState();
//        String verifier = Integer.valueOf(1).equals(platform.getPkceRequired())
//                ? officialOAuthClient.newCodeVerifier() : "";
//        OAuthStatePayload payload = new OAuthStatePayload();
//        payload.setUserId(appUserContext.userId());
//        payload.setTenantId(appUserContext.tenantId());
//        payload.setPlatformCode(code);
//        payload.setCodeVerifier(verifier);
//        payload.setRedirectUri(cred.getCallbackUrl());
//        redisService.set(RedisConstants.PUSH_OAUTH_STATE + state, JSON.toJSONString(payload),
//                STATE_TTL_MINUTES, TimeUnit.MINUTES);
//        String authorizeUrl = officialOAuthClient.buildAuthorizeUrl(platform, cred, state, verifier);
//        OAuthStartVO vo = new OAuthStartVO();
//        vo.setPlatformCode(code);
//        vo.setAuthUrl(authorizeUrl);
//        vo.setAuthorizeUrl(authorizeUrl);
//        vo.setCallbackUrl(cred.getCallbackUrl());
//        vo.setState(state);
//        log.info("OAuth info: {}", JSONUtil.toJsonStr(vo));
//        return vo;
//    }
//
//    @Override
//    @Transactional(rollbackFor = Exception.class)
//    public String handleCallback(String platformCode, Integer userId, String code, String state, String error, String errorDescription) {
//        String platform = PlatformCodes.apiCode(platformCode);
//        if (StringUtils.isNotBlank(error)) {
//            String detail = StringUtils.isBlank(errorDescription) ? error : error + "：" + errorDescription;
//            return html("绑定未完成", "官方授权未成功：" + detail);
//        }
//        if(userId == null && userId <= 0) {
//            return html("绑定失败", "OAuth callback地址配置失败，缺少用户ID");
//        }
//        if (StringUtils.isBlank(state)) {
//            return html("绑定失败", "缺少 OAuth state，无法校验授权来源");
//        }
//        String redisKey = RedisConstants.PUSH_OAUTH_STATE + state;
//        Object cached = redisService.get(redisKey);
//        redisService.delete(redisKey);
//        if (cached == null) {
//            return html("绑定失败", "授权状态已失效或无效，请回到 App 重新发起绑定");
//        }
//        OAuthStatePayload payload;
//        try {
//            payload = JSON.parseObject(String.valueOf(cached), OAuthStatePayload.class);
//        } catch (Exception e) {
//            return html("绑定失败", "授权状态无法解析，请重新发起绑定");
//        }
//        if (payload == null || !PlatformCodes.same(platform, payload.getPlatformCode())) {
//            return html("绑定失败", "授权状态与平台不匹配");
//        }
//        if (StringUtils.isBlank(code)) {
//            return html("绑定失败", "官方未返回授权码");
//        }
//        ChannelPlatform catalog = requirePlatform(platform);
//        PlatformAppCredentials cred = bindProperties.credentials(platform, userId);
//        if (!cred.ready()) {
//            return html("绑定失败", "平台应用凭证缺失，无法换取令牌");
//        }
//        if (!secretCipher.isConfigured()) {
//            return html("绑定失败", "服务器未配置令牌加密密钥，无法保存绑定");
//        }
//        OAuthTokenResult token = officialOAuthClient.exchange(catalog, cred, code,
//                payload.getCodeVerifier(), payload.getRedirectUri());
//        if (token == null || !token.isSuccess() || StringUtils.isBlank(token.getAccessToken())) {
//            String msg = token == null || StringUtils.isBlank(token.getErrorMessage())
//                    ? "官方换票失败" : token.getErrorMessage();
//            return html("绑定失败", msg);
//        }
//        log.info("-------X OAuthTokenResult: {}", JSONUtil.toJsonStr(token));
//        saveAccount(payload, catalog, token);
//        String name = StringUtils.defaultIfBlank(token.getPlatformUsername(), catalog.getPlatformName());
//        return html("绑定成功", "已绑定 " + name + "，请返回 App 继续发布。本次授权未在页面展示令牌。");
//    }
//
//    private void saveAccount(OAuthStatePayload payload, ChannelPlatform catalog, OAuthTokenResult token) {
//        String code = PlatformCodes.apiCode(catalog.getPlatformCode());
//        ChannelAccount account = findAccount(payload.getTenantId(), payload.getUserId(), code);
//        if (account == null) {
//            account = new ChannelAccount();
//            account.setTenantId(payload.getTenantId());
//            account.setUserId(payload.getUserId());
//            account.setDeleteMark(PushBizConstants.NOT_DELETED);
//        }
//        account.setPlatformCode(code);
//        account.setAuthType(StringUtils.defaultIfBlank(catalog.getAuthType(), "oauth2"));
//        account.setAccessTokenEnc(secretCipher.encrypt(token.getAccessToken()));
//        if (StringUtils.isNotBlank(token.getRefreshToken())) {
//            account.setRefreshTokenEnc(secretCipher.encrypt(token.getRefreshToken()));
//        }
//        account.setTokenExpireTime(token.getExpireTime());
//        account.setScope(token.getScope());
//        if (StringUtils.isNotBlank(token.getPlatformUserId())) {
//            account.setPlatformUserId(token.getPlatformUserId());
//        }
//        if (StringUtils.isNotBlank(token.getPlatformUsername())) {
//            account.setPlatformUsername(token.getPlatformUsername());
//        }
//        if (StringUtils.isNotBlank(token.getAvatarUrl())) {
//            account.setAvatarUrl(token.getAvatarUrl());
//        }
//        account.setAuthorizedTime(LocalDateTime.now());
//        account.setStatus(PushBizConstants.CHANNEL_NORMAL);
//        if (account.getId() == null) {
//            channelAccountService.save(account);
//        } else {
//            channelAccountService.updateById(account);
//        }
//    }
//
//    private ChannelPlatform requirePlatform(String code) {
//        ChannelPlatform platform = channelPlatformService.getOne(new LambdaQueryWrapper<ChannelPlatform>()
//                .eq(ChannelPlatform::getDeleteMark, PushBizConstants.NOT_DELETED)
//                .apply("lower(platform_code) = {0}", code)
//                .last("limit 1"), false);
//        if (platform == null) {
//            throw new AppBizException(AppErrorCodes.BIND_PLATFORM_UNSUPPORTED, "不支持的发布平台：" + code);
//        }
//        return platform;
//    }
//
//    private Map<String, ChannelAccount> loadBindings(Integer tenantId, Integer userId) {
//        List<ChannelAccount> accounts = channelAccountService.list(new LambdaQueryWrapper<ChannelAccount>()
//                .eq(ChannelAccount::getTenantId, tenantId)
//                .eq(ChannelAccount::getUserId, userId)
//                .eq(ChannelAccount::getDeleteMark, PushBizConstants.NOT_DELETED));
//        Map<String, ChannelAccount> map = new HashMap<String, ChannelAccount>();
//        for (ChannelAccount account : accounts) {
//            String code = PlatformCodes.apiCode(account.getPlatformCode());
//            ChannelAccount exist = map.get(code);
//            if (exist == null || moreRecent(account, exist)) {
//                map.put(code, account);
//            }
//        }
//        return map;
//    }
//
//    private ChannelAccount findAccount(Integer tenantId, Integer userId, String code) {
//        List<ChannelAccount> accounts = channelAccountService.list(new LambdaQueryWrapper<ChannelAccount>()
//                .eq(ChannelAccount::getTenantId, tenantId)
//                .eq(ChannelAccount::getUserId, userId)
//                .eq(ChannelAccount::getDeleteMark, PushBizConstants.NOT_DELETED)
//                .apply("lower(platform_code) = {0}", code)
//                .orderByDesc(ChannelAccount::getId));
//        return accounts == null || accounts.isEmpty() ? null : accounts.get(0);
//    }
//
//    private boolean moreRecent(ChannelAccount a, ChannelAccount b) {
//        if (a.getAuthorizedTime() != null && b.getAuthorizedTime() != null) {
//            return a.getAuthorizedTime().isAfter(b.getAuthorizedTime());
//        }
//        return a.getId() != null && b.getId() != null && a.getId() > b.getId();
//    }
//
//    private String statusName(Integer status) {
//        if (status == null) {
//            return "";
//        }
//        if (status == PushBizConstants.CHANNEL_NORMAL) {
//            return "正常";
//        }
//        if (status == PushBizConstants.CHANNEL_EXPIRED) {
//            return "授权失效";
//        }
//        if (status == PushBizConstants.CHANNEL_UNBOUND) {
//            return "已解绑";
//        }
//        return String.valueOf(status);
//    }
//
//    private String html(String title, String message) {
//        String safeTitle = escape(title);
//        String safeMsg = escape(message);
//        return "<!DOCTYPE html><html lang=\"zh-CN\"><head><meta charset=\"UTF-8\"><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">"
//                + "<title>" + safeTitle + "</title></head><body style=\"font-family:sans-serif;padding:24px;line-height:1.6\">"
//                + "<h2>" + safeTitle + "</h2><p>" + safeMsg + "</p></body></html>";
//    }
//
//    private String escape(String value) {
//        if (value == null) {
//            return "";
//        }
//        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
//    }
//}
