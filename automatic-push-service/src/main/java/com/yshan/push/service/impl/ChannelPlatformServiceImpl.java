package com.yshan.push.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yshan.common.core.service.impl.BaseServiceImpl;
import com.yshan.push.channel.BindProperties;
import com.yshan.push.constants.AppErrorCodes;
import com.yshan.push.constants.PlatformCodes;
import com.yshan.push.constants.PushBizConstants;
import com.yshan.push.entity.ChannelAccount;
import com.yshan.push.entity.ChannelPlatform;
import com.yshan.push.exception.AppBizException;
import com.yshan.push.mapper.ChannelPlatformMapper;
import com.yshan.push.service.ChannelAccountService;
import com.yshan.push.service.ChannelPlatformService;
import com.yshan.push.service.app.AppUserContext;
import com.yshan.push.vo.PublishPlatformCatalogVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 平台支持的发布平台枚举表
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChannelPlatformServiceImpl extends BaseServiceImpl<ChannelPlatformMapper, ChannelPlatform> implements ChannelPlatformService {

    private final AppUserContext appUserContext;
    private final BindProperties bindProperties;

    private final ChannelAccountService channelAccountService;

    @Override
    public List<ChannelPlatform> getAll() {
        return this.list(new LambdaQueryWrapper<ChannelPlatform>()
                .eq(ChannelPlatform::getDeleteMark, PushBizConstants.NOT_DELETED)
        );
    }

    @Override
    public ChannelPlatform requirePlatform(String code) {
        ChannelPlatform platform = this.getOne(new LambdaQueryWrapper<ChannelPlatform>()
                .eq(ChannelPlatform::getDeleteMark, PushBizConstants.NOT_DELETED)
                .apply("lower(platform_code) = {0}", code)
                .last("limit 1"), false);
        if (platform == null) {
            throw new AppBizException(AppErrorCodes.BIND_PLATFORM_UNSUPPORTED, "不支持的发布平台：" + code);
        }
        return platform;
    }

    @Override
    public ChannelPlatform requireAvailable(String code) {
        String normalized = code == null ? "" : code.trim();
        if (StringUtils.isBlank(normalized)) {
            throw new IllegalStateException("未支持的渠道：" + code);
        }
        ChannelPlatform platform = this.getOne(new LambdaQueryWrapper<ChannelPlatform>()
                .eq(ChannelPlatform::getDeleteMark, PushBizConstants.NOT_DELETED)
                .apply("lower(platform_code) = {0}", normalized.toLowerCase())
                .last("limit 1"), false);
        if (platform == null || StringUtils.isBlank(platform.getPlatformCode())) {
            throw new IllegalStateException("未支持的渠道：" + normalized);
        }
        if (!Integer.valueOf(0).equals(platform.getStatus())) {
            throw new IllegalStateException("渠道已停用：" + platform.getPlatformCode().trim());
        }
        return platform;
    }

    @Override
    public List<PublishPlatformCatalogVO> listPlatforms() {
        Integer tenantId = appUserContext.tenantId();
        Integer userId = appUserContext.userId();
        List<ChannelPlatform> platforms = this.list(new LambdaQueryWrapper<ChannelPlatform>()
                .eq(ChannelPlatform::getDeleteMark, PushBizConstants.NOT_DELETED)
                .eq(ChannelPlatform::getStatus, 0)
                .orderByAsc(ChannelPlatform::getSortOrder)
                .orderByAsc(ChannelPlatform::getId));
        Map<String, ChannelAccount> bound = channelAccountService.loadBindings(tenantId, userId);
//        List<ChannelAccount> accountList = channelAccountService.getByByTenantId(userId, tenantId);
        List<PublishPlatformCatalogVO> result = new ArrayList<PublishPlatformCatalogVO>();
        for (ChannelPlatform platform : platforms) {
            String code = PlatformCodes.apiCode(platform.getPlatformCode());
            PublishPlatformCatalogVO vo = new PublishPlatformCatalogVO();
            vo.setCode(code);
            vo.setName(platform.getPlatformName());
            vo.setPlatformCode(code);
            vo.setPlatformName(platform.getPlatformName());
            log.info("-----channelCode:{}", code);

            vo.setAuthUrlPath("/publish/platforms/" + code + "/auth-url");
            vo.setCallbackPath("/bind/" + code + "/callback");

            ChannelAccount account = bound.get(code);
            if(account != null) {
                if(StringUtils.isNotBlank(account.getClientId()) && StringUtils.isNotBlank(account.getClientSecret())) {
                    vo.setOauthConfigured(true);
                } else {
                    vo.setOauthConfigured(false);
                }
            }
            if (account != null && !Integer.valueOf(PushBizConstants.CHANNEL_UNBOUND).equals(account.getStatus())) {

                vo.setBound(Boolean.TRUE);
                vo.setChannelAccountId(account.getId());
//                vo.setPlatformUserId(account.getPlatformUserId());
                vo.setPlatformNickname(account.getPlatformNickname());
                vo.setPlatformUsername(account.getPlatformUsername());
                vo.setAvatarUrl(account.getAvatarUrl());
                vo.setBindStatus(account.getStatus());
                vo.setBindStatusName(statusName(account.getStatus()));
                vo.setAuthorizedTime(account.getAuthorizedTime());
            } else {
                vo.setBound(Boolean.FALSE);
            }
            result.add(vo);
        }
        return result;
    }

    private String statusName(Integer status) {
        if (status == null) {
            return "";
        }
        if (status == PushBizConstants.CHANNEL_NORMAL) {
            return "正常";
        }
        if (status == PushBizConstants.CHANNEL_EXPIRED) {
            return "授权失效";
        }
        if (status == PushBizConstants.CHANNEL_UNBOUND) {
            return "已解绑";
        }
        return String.valueOf(status);
    }

}
