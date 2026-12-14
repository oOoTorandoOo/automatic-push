package com.yshan.push.service.app;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yshan.push.constants.PushBizConstants;
import com.yshan.push.entity.ChannelAccount;
import com.yshan.push.entity.Plan;
import com.yshan.push.entity.Tenant;
import com.yshan.push.entity.UsageEvent;
import com.yshan.push.assets.entity.UserContentSource;
import com.yshan.push.entity.UserSubscription;
import com.yshan.push.service.ChannelAccountService;
import com.yshan.push.service.PlanService;
import com.yshan.push.service.UsageEventService;
import com.yshan.push.assets.service.UserContentSourceService;
import com.yshan.push.service.UserSubscriptionService;
import com.yshan.push.vo.MineQuotaVO;
import com.yshan.push.vo.MineSubscriptionVO;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QuotaService {

    private static final DateTimeFormatter PERIOD = DateTimeFormatter.ofPattern("yyyy-MM");

    private final UserSubscriptionService userSubscriptionService;
    private final PlanService planService;
    private final UsageEventService usageEventService;
    private final ChannelAccountService channelAccountService;
    private final UserContentSourceService userContentSourceService;

    public String periodKey(Tenant tenant, LocalDateTime now) {
        String tz = tenant == null || StringUtils.isBlank(tenant.getTimezone())
                ? PushBizConstants.DEFAULT_TIMEZONE : tenant.getTimezone();
        ZoneId zoneId;
        try {
            zoneId = ZoneId.of(tz);
        } catch (Exception e) {
            zoneId = ZoneId.of(PushBizConstants.DEFAULT_TIMEZONE);
        }
        LocalDateTime point = now == null ? LocalDateTime.now() : now;
        ZonedDateTime zoned = point.atZone(ZoneId.systemDefault()).withZoneSameInstant(zoneId);
        return zoned.format(PERIOD);
    }

    public UserSubscription currentSubscription(Integer tenantId) {
        if (tenantId == null) {
            return null;
        }
        List<UserSubscription> list = userSubscriptionService.list(new LambdaQueryWrapper<UserSubscription>()
                .eq(UserSubscription::getTenantId, tenantId)
                .eq(UserSubscription::getDeleteMark, PushBizConstants.NOT_DELETED)
                .in(UserSubscription::getStatus, Arrays.asList(PushBizConstants.SUB_TRIAL, PushBizConstants.SUB_ACTIVE))
                .orderByDesc(UserSubscription::getEndTime)
                .orderByDesc(UserSubscription::getId));
        LocalDateTime now = LocalDateTime.now();
        for (UserSubscription item : list) {
            if (item.getEndTime() == null || !item.getEndTime().isBefore(now)) {
                return item;
            }
        }
        return list.isEmpty() ? null : list.get(0);
    }

    public MineSubscriptionVO toSubscriptionVO(UserSubscription subscription) {
        if (subscription == null) {
            return null;
        }
        MineSubscriptionVO vo = new MineSubscriptionVO();
        vo.setSubscriptionId(subscription.getId());
        vo.setPlanId(subscription.getPlanId());
        vo.setStatus(subscription.getStatus());
        vo.setStartTime(subscription.getStartTime());
        vo.setEndTime(subscription.getEndTime());
        vo.setAutoRenew(subscription.getAutoRenew());
        if (subscription.getPlanId() != null) {
            Plan plan = planService.getById(subscription.getPlanId());
            if (plan != null) {
                vo.setPlanCode(plan.getPlanCode());
                vo.setPlanName(plan.getPlanName());
                vo.setPlanType(plan.getPlanType());
            }
        }
        return vo;
    }

    public MineQuotaVO buildQuota(Integer tenantId, Tenant tenant) {
        MineQuotaVO vo = new MineQuotaVO();
        String periodKey = periodKey(tenant, LocalDateTime.now());
        vo.setPeriodKey(periodKey);
        vo.setPublishUsed(sumUsage(tenantId, periodKey, PushBizConstants.EVENT_PUBLISH));
        vo.setAiUsed(sumUsage(tenantId, periodKey, PushBizConstants.EVENT_AI_GENERATE));
        vo.setAccountUsed(countAccounts(tenantId));
        vo.setSourceUsed(countSources(tenantId));

        UserSubscription subscription = currentSubscription(tenantId);
        Plan plan = subscription == null || subscription.getPlanId() == null ? null : planService.getById(subscription.getPlanId());
        if (plan != null) {
            vo.setPublishLimit(defaultZero(plan.getQuotaPublishMonth()));
            vo.setAiLimit(defaultZero(plan.getQuotaAiMonth()));
            vo.setAccountLimit(defaultZero(plan.getQuotaAccount()));
            vo.setSourceLimit(defaultZero(plan.getQuotaSource()));
        } else {
            vo.setPublishLimit(0);
            vo.setAiLimit(0);
            vo.setAccountLimit(0);
            vo.setSourceLimit(0);
        }
        return vo;
    }

    public void assertPublishQuota(Integer tenantId, Tenant tenant) {
        MineQuotaVO quota = buildQuota(tenantId, tenant);
        if (quota.getPublishLimit() != null && quota.getPublishLimit() > 0
                && quota.getPublishUsed() != null && quota.getPublishUsed() >= quota.getPublishLimit()) {
            throw new IllegalStateException("本月发布配额已用完");
        }
    }

    public void assertAiQuota(Integer tenantId, Tenant tenant) {
        MineQuotaVO quota = buildQuota(tenantId, tenant);
        if (quota.getAiLimit() != null && quota.getAiLimit() > 0
                && quota.getAiUsed() != null && quota.getAiUsed() >= quota.getAiLimit()) {
            throw new IllegalStateException("本月 AI 生成配额已用完");
        }
    }

    public void record(Integer tenantId, Integer userId, String eventType, Integer relatedId,
                       String relatedType, Tenant tenant, String remark) {
        UsageEvent event = new UsageEvent();
        event.setTenantId(tenantId);
        event.setUserId(userId);
        event.setEventType(eventType);
        event.setQuantity(1);
        event.setPeriodKey(periodKey(tenant, LocalDateTime.now()));
        event.setRelatedId(relatedId == null ? 0 : relatedId);
        event.setRelatedType(StringUtils.defaultString(relatedType));
        event.setTokenCount(0);
        event.setCostAmount(BigDecimal.ZERO);
        event.setOccurTime(LocalDateTime.now());
        event.setRemark(StringUtils.defaultString(remark));
        event.setDeleteMark(PushBizConstants.NOT_DELETED);
        usageEventService.save(event);
    }

    private int sumUsage(Integer tenantId, String periodKey, String eventType) {
        List<UsageEvent> list = usageEventService.list(new LambdaQueryWrapper<UsageEvent>()
                .eq(UsageEvent::getTenantId, tenantId)
                .eq(UsageEvent::getPeriodKey, periodKey)
                .eq(UsageEvent::getEventType, eventType)
                .eq(UsageEvent::getDeleteMark, PushBizConstants.NOT_DELETED));
        int sum = 0;
        for (UsageEvent event : list) {
            sum += event.getQuantity() == null ? 1 : event.getQuantity();
        }
        return sum;
    }

    private int countAccounts(Integer tenantId) {
        return (int) channelAccountService.count(new LambdaQueryWrapper<ChannelAccount>()
                .eq(ChannelAccount::getTenantId, tenantId)
                .eq(ChannelAccount::getDeleteMark, PushBizConstants.NOT_DELETED)
                .ne(ChannelAccount::getStatus, PushBizConstants.CHANNEL_UNBOUND));
    }

    private int countSources(Integer tenantId) {
        return (int) userContentSourceService.count(new LambdaQueryWrapper<UserContentSource>()
                .eq(UserContentSource::getTenantId, tenantId)
                .eq(UserContentSource::getDeleteMark, PushBizConstants.NOT_DELETED)
                .eq(UserContentSource::getStatus, PushBizConstants.USER_SOURCE_ENABLED));
    }

    private int defaultZero(Integer value) {
        return value == null ? 0 : value;
    }
}
