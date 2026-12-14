package com.yshan.push.service.app;

import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.push.constants.PushBizConstants;
import com.yshan.push.dto.app.PublishSubmitDTO;
import com.yshan.push.dto.app.PublishUpdateDTO;
import com.yshan.push.entity.AuditLog;
import com.yshan.push.entity.ChannelAccount;
import com.yshan.push.entity.PublishAttempt;
import com.yshan.push.entity.PublishJob;
import com.yshan.push.entity.PublishPlatform;
import com.yshan.push.entity.Tenant;
import com.yshan.push.entity.UserDraft;
import com.yshan.push.channel.OfficialPublishResult;
import com.yshan.push.factory.ChannelPlatformFactory;
import com.yshan.push.service.AuditLogService;
import com.yshan.push.service.ChannelAccountService;
import com.yshan.push.service.PublishAttemptService;
import com.yshan.push.service.PublishJobService;
import com.yshan.push.service.PublishPlatformService;
import com.yshan.push.service.UserDraftService;
import com.yshan.push.vo.PublishJobVO;
import com.yshan.push.vo.PublishPlatformVO;
import com.yshan.push.vo.PublishPreviewVO;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PublishAppServiceImpl implements PublishAppService {

    private final AppUserContext appUserContext;
    private final DraftAppService draftAppService;
    private final UserDraftService userDraftService;
    private final PublishJobService publishJobService;
    private final PublishPlatformService publishPlatformService;
    private final PublishAttemptService publishAttemptService;
    private final ChannelAccountService channelAccountService;
    private final ChannelPlatformFactory channelPlatformFactory;
    private final QuotaService quotaService;
    private final AuditLogService auditLogService;

    @Override
    public IPage<PublishJobVO> pageJobs(Page page, String tab) {
        Integer tenantId = appUserContext.tenantId();
        LambdaQueryWrapper<PublishJob> wrapper = new LambdaQueryWrapper<PublishJob>()
                .eq(PublishJob::getTenantId, tenantId)
                .eq(PublishJob::getDeleteMark, PushBizConstants.NOT_DELETED)
                .orderByDesc(PublishJob::getCreatedTime)
                .orderByDesc(PublishJob::getId);
        applyTab(wrapper, tab);
        Page<PublishJob> entityPage = new Page<PublishJob>(page.getCurrent(), page.getSize());
        IPage<PublishJob> raw = publishJobService.page(entityPage, wrapper);
        if ("allPlatform".equalsIgnoreCase(tab) || "all-platform".equalsIgnoreCase(tab)) {
            List<PublishJob> filtered = new ArrayList<PublishJob>();
            for (PublishJob job : raw.getRecords()) {
                if (isAllPlatformSuccess(job.getId())) {
                    filtered.add(job);
                }
            }
            raw.setRecords(filtered);
            raw.setTotal(filtered.size());
        }
        return raw.convert(this::toVo);
    }

    @Override
    public PublishJobVO detail(Integer jobId) {
        return toVo(requireOwnedJob(jobId));
    }

    @Override
    public PublishPreviewVO preview(Integer jobId) {
        PublishJob job = requireOwnedJob(jobId);
        UserDraft draft = draftAppService.requireOwnedDraft(job.getDraftId());
        PublishPreviewVO vo = new PublishPreviewVO();
        vo.setJobId(job.getId());
        vo.setDraftId(draft.getId());
        vo.setTitle(draft.getTitle());
        vo.setBody(draft.getBody());
        vo.setIsPublic(draft.getIsPublic());
        vo.setPublishType(job.getPublishType());
        vo.setScheduledTime(job.getScheduledTime());
        vo.setContentSnapshot(StringUtils.defaultIfBlank(job.getContentSnapshot(), draft.getBody()));
        vo.setPlatforms(platformVos(job.getId()));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PublishJobVO submit(PublishSubmitDTO dto) {
        if (dto == null || dto.getDraftId() == null) {
            throw new IllegalArgumentException("草稿ID不能为空");
        }
        Tenant tenant = appUserContext.tenant();
        Integer tenantId = tenant.getId();
        Integer userId = appUserContext.userId();
        UserDraft draft = draftAppService.requireOwnedDraft(dto.getDraftId());
        if (dto.getTitle() != null) {
            draft.setTitle(dto.getTitle());
        }
        if (dto.getBody() != null) {
            draft.setBody(dto.getBody());
        }
        draft.setIsPublic(PushBizConstants.defaultIsPublic(dto.getIsPublic()));
        if (StringUtils.isBlank(draft.getTitle()) || StringUtils.isBlank(draft.getBody())) {
            throw new IllegalArgumentException("标题和正文不能为空");
        }
        if (draft.getConfirmedBy() == null || draft.getConfirmedBy() == 0 || draft.getConfirmedTime() == null) {
            throw new IllegalStateException("请先确认草稿后再提交发布，系统不会自动发布未确认内容");
        }
        quotaService.assertPublishQuota(tenantId, tenant);

        List<ChannelAccount> accounts = resolveAccounts(tenantId, userId, dto.getChannelAccountIds());
        if (accounts.isEmpty()) {
            throw new IllegalStateException("请先绑定发布平台账号");
        }

        int publishType = dto.getPublishType() == null ? PushBizConstants.PUBLISH_TYPE_NOW : dto.getPublishType();
        if (publishType == PushBizConstants.PUBLISH_TYPE_SCHEDULE && dto.getScheduledTime() == null) {
            throw new IllegalArgumentException("定时发布请填写计划发布时间");
        }
        if (publishType == PushBizConstants.PUBLISH_TYPE_NOW) {
            dto.setScheduledTime(null);
        }

        draft.setContentHash(DigestUtil.md5Hex(draft.getBody()));
        draft.setStatus(PushBizConstants.DRAFT_SCHEDULED);
        userDraftService.updateById(draft);
//        getTenantIdAndDraftId
        PublishJob job = publishJobService.getTenantIdAndDraftId(tenantId, draft.getId());
        if(job == null) {
            job = new PublishJob();
            job.setTenantId(tenantId);
            job.setDraftId(draft.getId());
            job.setPlatformCode(joinPlatformCodes(accounts));
            job.setContentSnapshot(draft.getBody());
            job.setContentHash(draft.getContentHash());
            job.setPublishType(publishType);
            job.setScheduledTime(dto.getScheduledTime());
            job.setStatus(PushBizConstants.JOB_PENDING);
            job.setRetryCount(0);
            job.setMaxRetry(PushBizConstants.DEFAULT_MAX_RETRY);
            job.setCreatedBy(userId);
            job.setDeleteMark(PushBizConstants.NOT_DELETED);
            publishJobService.save(job);
        } else {
            job.setContentSnapshot(draft.getBody());
            job.setContentHash(draft.getContentHash());
            job.setPublishType(publishType);
            job.setScheduledTime(dto.getScheduledTime());
            job.setStatus(PushBizConstants.JOB_PENDING);
            job.setRetryCount(0);
            job.setMaxRetry(PushBizConstants.DEFAULT_MAX_RETRY);
            publishJobService.updateById(job);
        }

        for (ChannelAccount account : accounts) {
            PublishPlatform platform = publishPlatformService.getDraftIdAndPlatformCode(draft.getId(), account.getPlatformCode());
            if (platform == null) {
                platform = new PublishPlatform();
                platform.setJobId(job.getId());
                platform.setDraftId(draft.getId());
                platform.setPlatformCode(account.getPlatformCode());
                platform.setChannelAccountId(account.getId());
                platform.setStatus(PushBizConstants.JOB_PENDING);
                platform.setLastErrorMsg("");
                platform.setPlatformPostId("");
                platform.setPlatformPostUrl("");
                platform.setDeleteMark(PushBizConstants.NOT_DELETED);
                publishPlatformService.save(platform);
            }
        }

        writeAudit(tenantId, userId, "submit_publish", "job", job.getId(), "提交发布任务");

        if (publishType == PushBizConstants.PUBLISH_TYPE_NOW) {
            executeJob(job, draft, false);
        }
        return toVo(publishJobService.getById(job.getId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PublishJobVO update(Integer jobId, PublishUpdateDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("请求不能为空");
        }
        PublishJob job = requireOwnedJob(jobId);
//        if (!isPendingLike(job.getStatus())) {
//            throw new IllegalStateException("仅待发布或失败的任务可以编辑");
//        }
        UserDraft draft = draftAppService.requireOwnedDraft(job.getDraftId());
        if (dto.getTitle() != null) {
            draft.setTitle(dto.getTitle());
        }
        if (dto.getBody() != null) {
            draft.setBody(dto.getBody());
        }
        if (dto.getIsPublic() != null) {
            draft.setIsPublic(dto.getIsPublic());
        }
        if (StringUtils.isBlank(draft.getTitle()) || StringUtils.isBlank(draft.getBody())) {
            throw new IllegalArgumentException("标题和正文不能为空");
        }
        draft.setContentHash(DigestUtil.md5Hex(draft.getBody()));
        userDraftService.updateById(draft);

        job.setContentSnapshot(draft.getBody());
        job.setContentHash(draft.getContentHash());
        if (dto.getPublishType() != null) {
            job.setPublishType(dto.getPublishType());
        }
        if (dto.getScheduledTime() != null) {
            job.setScheduledTime(dto.getScheduledTime());
            job.setPublishType(PushBizConstants.PUBLISH_TYPE_SCHEDULE);
        }
        if (Integer.valueOf(PushBizConstants.PUBLISH_TYPE_NOW).equals(job.getPublishType())) {
            job.setScheduledTime(null);
        }
        publishJobService.updateById(job);
        return toVo(job);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PublishJobVO send(Integer jobId, PublishUpdateDTO dto) {
        if (dto == null) {
            dto = new PublishUpdateDTO();
        }
        dto.setPublishType(PushBizConstants.PUBLISH_TYPE_NOW);
        dto.setScheduledTime(null);
        update(jobId, dto);

        PublishJob job = requireOwnedJob(jobId);
        if (Integer.valueOf(PushBizConstants.JOB_PUBLISHING).equals(job.getStatus())) {
            throw new IllegalStateException("任务正在发布");
        }
        UserDraft draft = draftAppService.requireOwnedDraft(job.getDraftId());
        if (draft.getConfirmedBy() == null || draft.getConfirmedBy() == 0 || draft.getConfirmedTime() == null) {
            throw new IllegalStateException("请先确认草稿后再发送，系统不会自动发布未确认内容");
        }
        quotaService.assertPublishQuota(job.getTenantId(), appUserContext.tenant());
        syncPlatforms(job, draft, dto.getChannelAccountIds());
        if (!hasPlatformToSend(job.getId())) {
            throw new IllegalStateException("所选平台已发布成功");
        }
        boolean retryFailedOnly = hasSuccessfulPlatform(job.getId());
        executeJob(job, draft, retryFailedOnly);
        return toVo(publishJobService.getById(job.getId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PublishJobVO retry(Integer jobId) {
        PublishJob job = requireOwnedJob(jobId);
        if (!Integer.valueOf(PushBizConstants.JOB_FAILED).equals(job.getStatus())
                && !Integer.valueOf(PushBizConstants.JOB_DEAD).equals(job.getStatus())) {
            throw new IllegalStateException("仅发布失败的任务可以重试");
        }
        int maxRetry = job.getMaxRetry() == null ? PushBizConstants.DEFAULT_MAX_RETRY : job.getMaxRetry();
        int retryCount = job.getRetryCount() == null ? 0 : job.getRetryCount();
        if (retryCount >= maxRetry) {
            throw new IllegalStateException("已达到最大重试次数");
        }
        job.setRetryCount(retryCount + 1);
        job.setStatus(PushBizConstants.JOB_PENDING);
        publishJobService.updateById(job);
        UserDraft draft = draftAppService.requireOwnedDraft(job.getDraftId());
        executeJob(job, draft, true);
        return toVo(publishJobService.getById(job.getId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Integer jobId) {
        PublishJob job = requireOwnedJob(jobId);
        if (Integer.valueOf(PushBizConstants.JOB_SUCCESS).equals(job.getStatus())) {
            throw new IllegalStateException("已成功的任务不能取消");
        }
        job.setStatus(PushBizConstants.JOB_CANCELLED);
        publishJobService.updateById(job);
        List<PublishPlatform> platforms = platformsOf(job.getId());
        for (PublishPlatform platform : platforms) {
            if (!Integer.valueOf(PushBizConstants.JOB_SUCCESS).equals(platform.getStatus())) {
                platform.setStatus(PushBizConstants.JOB_CANCELLED);
                publishPlatformService.updateById(platform);
            }
        }
    }
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer jobId) {
        PublishJob job = requireOwnedJob(jobId);
        if (Integer.valueOf(PushBizConstants.JOB_SUCCESS).equals(job.getStatus())) {
            throw new IllegalStateException("已成功的任务不能删除");
        }
        job.setDeleteMark(PushBizConstants.DELETED);
        publishJobService.updateById(job);
        List<PublishPlatform> platforms = platformsOf(job.getId());
        for (PublishPlatform platform : platforms) {
            publishPlatformService.deleteById(platform.getId());

        }
    }

    private void executeJob(PublishJob job, UserDraft draft, boolean retryFailedOnly) {
        job.setStatus(PushBizConstants.JOB_PUBLISHING);
        publishJobService.updateById(job);
        boolean allSuccess = true;
        boolean anySuccess = false;
        List<PublishPlatform> platforms = platformsOf(job.getId());
        for (PublishPlatform platform : platforms) {
            if (retryFailedOnly && Integer.valueOf(PushBizConstants.JOB_SUCCESS).equals(platform.getStatus())) {
                anySuccess = true;
                continue;
            }
            if (Integer.valueOf(PushBizConstants.JOB_CANCELLED).equals(platform.getStatus())) {
                continue;
            }
            OfficialPublishResult result = publishOne(job, draft, platform);
            if (result.isSuccess()) {
                anySuccess = true;
            } else {
                allSuccess = false;
            }
        }
        if (allSuccess) {
            job.setStatus(PushBizConstants.JOB_SUCCESS);
            job.setPublishedTime(LocalDateTime.now());
            draft.setStatus(PushBizConstants.DRAFT_PUBLISHED);
            userDraftService.updateById(draft);
            quotaService.record(job.getTenantId(), job.getCreatedBy(), PushBizConstants.EVENT_PUBLISH,
                    job.getId(), "job", appUserContext.tenant(), "publish success");
        } else {
            int maxRetry = job.getMaxRetry() == null ? PushBizConstants.DEFAULT_MAX_RETRY : job.getMaxRetry();
            int retryCount = job.getRetryCount() == null ? 0 : job.getRetryCount();
            job.setStatus(retryCount >= maxRetry ? PushBizConstants.JOB_DEAD : PushBizConstants.JOB_FAILED);
            if (!anySuccess) {
                // keep draft scheduled/confirmed so user can edit and retry
                if (!Integer.valueOf(PushBizConstants.DRAFT_PUBLISHED).equals(draft.getStatus())) {
                    draft.setStatus(PushBizConstants.DRAFT_SCHEDULED);
                    userDraftService.updateById(draft);
                }
            }
        }
        publishJobService.updateById(job);
    }

    private OfficialPublishResult publishOne(PublishJob job, UserDraft draft, PublishPlatform platform) {
        platform.setStatus(PushBizConstants.JOB_PUBLISHING);
        publishPlatformService.updateById(platform);

        ChannelAccount account = channelAccountService.getById(platform.getChannelAccountId());
        int attemptNo = nextAttemptNo(job.getId(), platform.getPlatformCode());
        PublishAttempt attempt = new PublishAttempt();
        attempt.setTenantId(job.getTenantId());
        attempt.setJobId(job.getId());
        attempt.setPlatformCode(platform.getPlatformCode());
        attempt.setAttemptNo(attemptNo);
        attempt.setStartedTime(LocalDateTime.now());
        attempt.setDeleteMark(PushBizConstants.NOT_DELETED);

        OfficialPublishResult result;
        if (account == null || Integer.valueOf(PushBizConstants.CHANNEL_UNBOUND).equals(account.getStatus())) {
            result = OfficialPublishResult.fail("CHANNEL_MISSING", "绑定账号不存在或已解绑", null, false);
        } else {
            boolean isPublic = !Integer.valueOf(PushBizConstants.IS_PUBLIC_NO).equals(draft.getIsPublic());
            String body = StringUtils.defaultIfBlank(job.getContentSnapshot(), draft.getBody());
            try {
                result = channelPlatformFactory.get(account.getPlatformCode())
                        .publish(account, draft.getTitle(), body, isPublic);
            } catch (IllegalStateException ex) {
                result = OfficialPublishResult.fail("PLATFORM_CLIENT_MISSING", ex.getMessage(), null, false);
            }
        }

        attempt.setFinishedTime(LocalDateTime.now());
        attempt.setResultCode(StringUtils.defaultString(result.getResultCode()));
        attempt.setErrorMessage(StringUtils.defaultString(result.getErrorMessage()));
        attempt.setResponseSummary(StringUtils.defaultString(result.getResponseSummary()));
        attempt.setStatus(result.isSuccess() ? PushBizConstants.ATTEMPT_SUCCESS : PushBizConstants.ATTEMPT_FAILED);
        publishAttemptService.save(attempt);

        if (result.isSuccess()) {
            platform.setStatus(PushBizConstants.JOB_SUCCESS);
            platform.setPublishedTime(LocalDateTime.now());
            platform.setPlatformPostId(StringUtils.defaultString(result.getPlatformPostId()));
            platform.setPlatformPostUrl(StringUtils.defaultString(result.getPlatformPostUrl()));
            platform.setLastErrorMsg("");
        } else {
            platform.setStatus(PushBizConstants.JOB_FAILED);
            platform.setLastErrorMsg(StringUtils.defaultString(result.getErrorMessage()));
        }
        publishPlatformService.updateById(platform);
        return result;
    }

    private PublishJob requireOwnedJob(Integer jobId) {
        if (jobId == null) {
            throw new IllegalArgumentException("任务ID不能为空");
        }
        PublishJob job = publishJobService.getById(jobId);
        Integer tenantId = appUserContext.tenantId();
        if (job == null || Integer.valueOf(PushBizConstants.DELETED).equals(job.getDeleteMark())
                || !tenantId.equals(job.getTenantId())) {
            throw new IllegalArgumentException("发布任务不存在");
        }
        return job;
    }

    private List<ChannelAccount> resolveAccounts(Integer tenantId, Integer userId, List<Integer> ids) {
        LambdaQueryWrapper<ChannelAccount> wrapper = new LambdaQueryWrapper<ChannelAccount>()
                .eq(ChannelAccount::getTenantId, tenantId)
                .eq(ChannelAccount::getUserId, userId)
                .eq(ChannelAccount::getStatus, PushBizConstants.CHANNEL_NORMAL)
                .eq(ChannelAccount::getDeleteMark, PushBizConstants.NOT_DELETED);
        if (ids != null && !ids.isEmpty()) {
            wrapper.in(ChannelAccount::getId, ids);
        }
        return channelAccountService.list(wrapper);
    }

    private void applyTab(LambdaQueryWrapper<PublishJob> wrapper, String tab) {
        if (StringUtils.isBlank(tab) || "all".equalsIgnoreCase(tab)) {
            return;
        }
        if ("unpublished".equalsIgnoreCase(tab) || "pending".equalsIgnoreCase(tab)) {
            wrapper.in(PublishJob::getStatus, Arrays.asList(PushBizConstants.JOB_PENDING, PushBizConstants.JOB_PUBLISHING));
        } else if ("published".equalsIgnoreCase(tab) || "success".equalsIgnoreCase(tab)) {
            wrapper.eq(PublishJob::getStatus, PushBizConstants.JOB_SUCCESS);
        } else if ("failed".equalsIgnoreCase(tab)) {
            wrapper.in(PublishJob::getStatus, Arrays.asList(PushBizConstants.JOB_FAILED, PushBizConstants.JOB_DEAD));
        }
    }

    private boolean isAllPlatformSuccess(Integer jobId) {
        List<PublishPlatform> platforms = platformsOf(jobId);
        if (platforms.isEmpty()) {
            return false;
        }
        for (PublishPlatform platform : platforms) {
            if (!Integer.valueOf(PushBizConstants.JOB_SUCCESS).equals(platform.getStatus())) {
                return false;
            }
        }
        return true;
    }

    private void syncPlatforms(PublishJob job, UserDraft draft, List<Integer> channelAccountIds) {
        List<ChannelAccount> accounts = resolveAccounts(job.getTenantId(), appUserContext.userId(), channelAccountIds);
        if (accounts.isEmpty()) {
            throw new IllegalStateException("请先绑定发布平台账号");
        }
        Set<Integer> wanted = new HashSet<Integer>();
        for (ChannelAccount account : accounts) {
            wanted.add(account.getId());
        }
        Set<Integer> present = new HashSet<Integer>();
        for (PublishPlatform platform : platformsOf(job.getId())) {
            Integer accountId = platform.getChannelAccountId();
            if (accountId == null || !wanted.contains(accountId)) {
                if (!Integer.valueOf(PushBizConstants.JOB_SUCCESS).equals(platform.getStatus())) {
                    platform.setStatus(PushBizConstants.JOB_CANCELLED);
                    publishPlatformService.updateById(platform);
                }
                continue;
            }
            present.add(accountId);
            if (!Integer.valueOf(PushBizConstants.JOB_SUCCESS).equals(platform.getStatus())) {
                platform.setStatus(PushBizConstants.JOB_PENDING);
                platform.setLastErrorMsg("");
                publishPlatformService.updateById(platform);
            }
        }
        for (ChannelAccount account : accounts) {
            if (present.contains(account.getId())) {
                continue;
            }
            PublishPlatform platform = new PublishPlatform();
            platform.setJobId(job.getId());
            platform.setDraftId(draft.getId());
            platform.setPlatformCode(account.getPlatformCode());
            platform.setChannelAccountId(account.getId());
            platform.setStatus(PushBizConstants.JOB_PENDING);
            platform.setLastErrorMsg("");
            platform.setPlatformPostId("");
            platform.setPlatformPostUrl("");
            platform.setDeleteMark(PushBizConstants.NOT_DELETED);
            publishPlatformService.save(platform);
        }
        job.setPlatformCode(joinPlatformCodes(accounts));
        job.setStatus(PushBizConstants.JOB_PENDING);
        publishJobService.updateById(job);
    }

    private boolean hasPlatformToSend(Integer jobId) {
        for (PublishPlatform platform : platformsOf(jobId)) {
            if (!Integer.valueOf(PushBizConstants.JOB_SUCCESS).equals(platform.getStatus())
                    && !Integer.valueOf(PushBizConstants.JOB_CANCELLED).equals(platform.getStatus())) {
                return true;
            }
        }
        return false;
    }

    private boolean hasSuccessfulPlatform(Integer jobId) {
        for (PublishPlatform platform : platformsOf(jobId)) {
            if (Integer.valueOf(PushBizConstants.JOB_SUCCESS).equals(platform.getStatus())) {
                return true;
            }
        }
        return false;
    }

    private List<PublishPlatform> platformsOf(Integer jobId) {
        return publishPlatformService.list(new LambdaQueryWrapper<PublishPlatform>()
                .eq(PublishPlatform::getJobId, jobId)
                .eq(PublishPlatform::getDeleteMark, PushBizConstants.NOT_DELETED)
                .orderByAsc(PublishPlatform::getId));
    }

    private List<PublishPlatformVO> platformVos(Integer jobId) {
        List<PublishPlatform> platforms = platformsOf(jobId);
        Set<Integer> accountIds = new HashSet<Integer>();
        for (PublishPlatform platform : platforms) {
            if (platform.getChannelAccountId() != null) {
                accountIds.add(platform.getChannelAccountId());
            }
        }
        Map<Integer, ChannelAccount> accountMap = new HashMap<Integer, ChannelAccount>();
        if (!accountIds.isEmpty()) {
            List<ChannelAccount> accounts = channelAccountService.listByIds(accountIds);
            for (ChannelAccount account : accounts) {
                accountMap.put(account.getId(), account);
            }
        }
        List<PublishPlatformVO> result = new ArrayList<PublishPlatformVO>();
        for (PublishPlatform platform : platforms) {
            PublishPlatformVO vo = new PublishPlatformVO();
            vo.setId(platform.getId());
            vo.setPlatformCode(platform.getPlatformCode());
            vo.setChannelAccountId(platform.getChannelAccountId());
            vo.setStatus(platform.getStatus());
            vo.setStatusName(jobStatusName(platform.getStatus()));
            vo.setLastErrorMsg(platform.getLastErrorMsg());
            vo.setPublishedTime(platform.getPublishedTime());
            vo.setPlatformPostId(platform.getPlatformPostId());
            vo.setPlatformPostUrl(platform.getPlatformPostUrl());
            ChannelAccount account = accountMap.get(platform.getChannelAccountId());
            if (account != null) {
                vo.setPlatformUsername(account.getPlatformUsername());
            }
            result.add(vo);
        }
        return result;
    }

    private PublishJobVO toVo(PublishJob job) {
        UserDraft draft = job.getDraftId() == null ? null : userDraftService.getById(job.getDraftId());
        PublishJobVO vo = new PublishJobVO();
        vo.setId(job.getId());
        vo.setDraftId(job.getDraftId());
        vo.setPlatformCode(job.getPlatformCode());
        vo.setPublishType(job.getPublishType());
        vo.setScheduledTime(job.getScheduledTime());
        vo.setStatus(job.getStatus());
        vo.setStatusName(jobStatusName(job.getStatus()));
        vo.setRetryCount(job.getRetryCount());
        vo.setMaxRetry(job.getMaxRetry());
        vo.setPublishedTime(job.getPublishedTime());
        vo.setCreatedTime(job.getCreatedTime());
        vo.setCanRetry(Integer.valueOf(PushBizConstants.JOB_FAILED).equals(job.getStatus())
                || Integer.valueOf(PushBizConstants.JOB_DEAD).equals(job.getStatus()));
        vo.setPlatforms(platformVos(job.getId()));
        vo.setAllPlatformSuccess(isAllPlatformSuccess(job.getId()));
        if (draft != null) {
            vo.setTitle(draft.getTitle());
            vo.setBody(draft.getBody());
            vo.setIsPublic(draft.getIsPublic());
        }
        return vo;
    }

    private String joinPlatformCodes(List<ChannelAccount> accounts) {
        Set<String> codes = new HashSet<String>();
        StringBuilder sb = new StringBuilder();
        for (ChannelAccount account : accounts) {
            if (StringUtils.isBlank(account.getPlatformCode()) || !codes.add(account.getPlatformCode())) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(",");
            }
            sb.append(account.getPlatformCode());
        }
        return sb.toString();
    }

    private int nextAttemptNo(Integer jobId, String platformCode) {
        long count = publishAttemptService.count(new LambdaQueryWrapper<PublishAttempt>()
                .eq(PublishAttempt::getJobId, jobId)
                .eq(PublishAttempt::getPlatformCode, platformCode)
                .eq(PublishAttempt::getDeleteMark, PushBizConstants.NOT_DELETED));
        return (int) count + 1;
    }

    private boolean isPendingLike(Integer status) {
        return Integer.valueOf(PushBizConstants.JOB_PENDING).equals(status)
                || Integer.valueOf(PushBizConstants.JOB_FAILED).equals(status)
                || Integer.valueOf(PushBizConstants.JOB_DEAD).equals(status);
    }

    private String jobStatusName(Integer status) {
        if (status == null) {
            return "";
        }
        switch (status) {
            case PushBizConstants.JOB_PENDING:
                return "待发布";
            case PushBizConstants.JOB_PUBLISHING:
                return "发布中";
            case PushBizConstants.JOB_SUCCESS:
                return "成功";
            case PushBizConstants.JOB_FAILED:
                return "失败";
            case PushBizConstants.JOB_CANCELLED:
                return "已取消";
            case PushBizConstants.JOB_DEAD:
                return "死信";
            default:
                return String.valueOf(status);
        }
    }

    private void writeAudit(Integer tenantId, Integer userId, String action, String targetType, Integer targetId, String detail) {
        AuditLog log = new AuditLog();
        log.setTenantId(tenantId);
        log.setUserId(userId);
        log.setActionType(action);
        log.setTargetType(targetType);
        log.setTargetId(targetId);
        log.setIp("");
        log.setDetail(detail);
        log.setDeleteMark(PushBizConstants.NOT_DELETED);
        auditLogService.save(log);
    }
}
