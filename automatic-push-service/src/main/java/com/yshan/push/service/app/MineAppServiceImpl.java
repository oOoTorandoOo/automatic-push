package com.yshan.push.service.app;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.push.constants.PlatformCodes;
import com.yshan.push.constants.PushBizConstants;
import com.yshan.push.entity.ChannelAccount;
import com.yshan.push.entity.Tenant;
import com.yshan.push.entity.UserInfo;
import com.yshan.push.service.ChannelAccountService;
import com.yshan.push.vo.ChannelBindingVO;
import com.yshan.push.vo.DraftVO;
import com.yshan.push.vo.MineProfileVO;
import com.yshan.push.vo.MineQuotaVO;
import com.yshan.push.vo.MineSubscriptionVO;
import com.yshan.push.vo.PublishJobVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MineAppServiceImpl implements MineAppService {

    private final AppUserContext appUserContext;
    private final QuotaService quotaService;
    private final DraftAppService draftAppService;
    private final PublishAppService publishAppService;
    private final ChannelAccountService channelAccountService;

    @Override
    public MineProfileVO profile() {
        UserInfo user = appUserContext.userInfo();
        Tenant tenant = appUserContext.tenant();
        MineProfileVO vo = new MineProfileVO();
        vo.setUserId(user.getId());
        vo.setTenantId(tenant.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setMobile(user.getMobile());
        vo.setMemberType(user.getMemberType());
        vo.setMemberExpireTime(user.getMemberExpireTime());
        vo.setPoints(user.getPoints());
        vo.setTimezone(tenant.getTimezone());
        vo.setLocale(tenant.getLocale());
        vo.setSubscription(quotaService.toSubscriptionVO(quotaService.currentSubscription(tenant.getId())));
        vo.setQuota(quotaService.buildQuota(tenant.getId(), tenant));
        return vo;
    }

    @Override
    public MineSubscriptionVO subscription() {
        Tenant tenant = appUserContext.tenant();
        return quotaService.toSubscriptionVO(quotaService.currentSubscription(tenant.getId()));
    }

    @Override
    public MineQuotaVO quota() {
        Tenant tenant = appUserContext.tenant();
        return quotaService.buildQuota(tenant.getId(), tenant);
    }

    @Override
    public IPage<DraftVO> selectedUncreated(Page page) {
        return draftAppService.pagePool(page, null, Boolean.TRUE);
    }

    @Override
    public IPage<PublishJobVO> myPublished(Page page) {
        return publishAppService.pageJobs(page, "published");
    }

    @Override
    public List<ChannelBindingVO> bindings() {
        Integer tenantId = appUserContext.tenantId();
        Integer userId = appUserContext.userId();
        List<ChannelAccount> accounts = channelAccountService.list(new LambdaQueryWrapper<ChannelAccount>()
                .eq(ChannelAccount::getTenantId, tenantId)
                .eq(ChannelAccount::getUserId, userId)
                .eq(ChannelAccount::getDeleteMark, PushBizConstants.NOT_DELETED)
                .orderByDesc(ChannelAccount::getAuthorizedTime)
                .orderByDesc(ChannelAccount::getId));
        List<ChannelBindingVO> result = new ArrayList<ChannelBindingVO>();
        for (ChannelAccount account : accounts) {
            ChannelBindingVO vo = new ChannelBindingVO();
            vo.setId(account.getId());
            vo.setPlatformCode(PlatformCodes.apiCode(account.getPlatformCode()));
            vo.setPlatformUserId(account.getPlatformUserId());
            vo.setPlatformUsername(account.getPlatformUsername());
            vo.setAvatarUrl(account.getAvatarUrl());
            vo.setAuthType(account.getAuthType());
            vo.setTokenExpireTime(account.getTokenExpireTime());
            vo.setAuthorizedTime(account.getAuthorizedTime());
            vo.setStatus(account.getStatus());
            vo.setStatusName(statusName(account.getStatus()));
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
