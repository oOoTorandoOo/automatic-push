package com.yshan.push.service.app;

import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.push.constants.AppErrorCodes;
import com.yshan.push.constants.PushBizConstants;
import com.yshan.push.dto.app.DraftConfirmDTO;
import com.yshan.push.dto.app.DraftManualDTO;
import com.yshan.push.dto.app.DraftGenerateDTO;
import com.yshan.push.dto.app.DraftSaveDTO;
import com.yshan.push.assets.entity.ContentAssets;
import com.yshan.push.exception.AppBizException;
import com.yshan.push.vo.AiGeneratedContent;
import com.yshan.push.entity.Tenant;
import com.yshan.push.entity.UserDraft;
import com.yshan.push.assets.service.ContentAssetsService;
import com.yshan.push.service.UserDraftService;
import com.yshan.push.vo.DraftVO;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class DraftAppServiceImpl implements DraftAppService {

    private final AppUserContext appUserContext;
    private final UserDraftService userDraftService;
    private final ContentAssetsService contentAssetsService;
    private final QuotaService quotaService;
    private final AiAppService aiAppService;

    @Override
    public IPage<DraftVO> pagePool(Page page, Integer status, Boolean uncreatedOnly) {
        Integer tenantId = appUserContext.tenantId();
        LambdaQueryWrapper<UserDraft> wrapper = new LambdaQueryWrapper<UserDraft>()
                .eq(UserDraft::getTenantId, tenantId)
                .eq(UserDraft::getDeleteMark, PushBizConstants.NOT_DELETED)
                .orderByDesc(UserDraft::getUpdatedTime)
                .orderByDesc(UserDraft::getId);
        if (status != null) {
            wrapper.eq(UserDraft::getStatus, status);
        }

        Page<UserDraft> entityPage = new Page<UserDraft>(page.getCurrent(), page.getSize());
        return userDraftService.page(entityPage, wrapper).convert(this::toVo);
    }

    @Override
    public DraftVO detail(Integer id) {
        return toVo(requireOwnedDraft(id));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DraftVO save(Integer id, DraftSaveDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("请求不能为空");
        }
        UserDraft draft = requireOwnedDraft(id);
        assertEditable(draft);
        if (dto.getTitle() != null) {
            draft.setTitle(dto.getTitle());
        }
        if (dto.getBody() != null) {
            draft.setBody(dto.getBody());
            draft.setContentHash(DigestUtil.md5Hex(StringUtils.defaultString(dto.getBody())));
        }
        if (dto.getTargetLang() != null) {
            draft.setTargetLang(dto.getTargetLang());
        }
        if (dto.getPersona() != null) {
            draft.setPersona(dto.getPersona());
        }
        if (dto.getIsPublic() != null) {
            draft.setIsPublic(dto.getIsPublic());
        }
        if (draft.getStatus() == null || draft.getStatus() == PushBizConstants.DRAFT_GENERATED) {
            if (StringUtils.isNotBlank(draft.getBody())) {
                draft.setStatus(PushBizConstants.DRAFT_POLISHED);
            }
        }
        if (!userDraftService.updateById(draft)) {
            throw new IllegalStateException("草稿保存失败");
        }
        return toVo(draft);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DraftVO confirm(Integer id, DraftConfirmDTO dto) {
        UserDraft draft = requireOwnedDraft(id);
        if (Integer.valueOf(PushBizConstants.DRAFT_CANCELLED).equals(draft.getStatus())
                || Integer.valueOf(PushBizConstants.DRAFT_PUBLISHED).equals(draft.getStatus())) {
            throw new IllegalStateException("当前状态不可确认");
        }
        if (dto != null) {
            if (dto.getTitle() != null) {
                draft.setTitle(dto.getTitle());
            }
            if (dto.getBody() != null) {
                draft.setBody(dto.getBody());
            }
        }
        if (StringUtils.isBlank(draft.getTitle()) && StringUtils.isBlank(draft.getBody())) {
            throw new IllegalArgumentException("确认前标题和正文不能都为空");
        }
        if (StringUtils.isBlank(draft.getTitle())) {
            throw new IllegalArgumentException("请填写标题后再确认");
        }
        if (StringUtils.isBlank(draft.getBody())) {
            throw new IllegalArgumentException("请填写正文后再确认");
        }
        draft.setContentHash(DigestUtil.md5Hex(draft.getBody()));
        if (dto == null || dto.getIsPublic() == null) {
            draft.setIsPublic(PushBizConstants.defaultIsPublic(draft.getIsPublic() == null ? null : draft.getIsPublic()));
            if (dto == null || dto.getIsPublic() == null) {
                // 提交未传时按产品约定置为公开
                draft.setIsPublic(PushBizConstants.IS_PUBLIC_YES);
            }
        } else {
            draft.setIsPublic(dto.getIsPublic());
        }
        draft.setConfirmedBy(appUserContext.userId().intValue());
        draft.setConfirmedTime(LocalDateTime.now());
        draft.setStatus(PushBizConstants.DRAFT_CONFIRMED);
        if (!userDraftService.updateById(draft)) {
            throw new IllegalStateException("草稿确认失败");
        }
        return toVo(draft);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DraftVO createManual(DraftManualDTO dto) {
        if (dto == null || (StringUtils.isBlank(dto.getTitle()) && StringUtils.isBlank(dto.getBody()))) {
            throw new IllegalArgumentException("不能提交空内容，请填写标题或正文");
        }
        if (StringUtils.isBlank(dto.getTitle())) {
            throw new IllegalArgumentException("请填写标题");
        }
        if (StringUtils.isBlank(dto.getBody())) {
            throw new IllegalArgumentException("请填写正文");
        }
        Integer tenantId = appUserContext.tenantId();
        Integer userId = appUserContext.userId();
        Integer assetsId = dto.getAssetsId() == null ? 0 : dto.getAssetsId();
        if (assetsId > 0) {
            ContentAssets assets = contentAssetsService.getById(assetsId);
            if (assets == null || Integer.valueOf(PushBizConstants.DELETED).equals(assets.getDeleteMark())) {
                throw new IllegalArgumentException("关联素材不存在");
            }
        }
        UserDraft draft = new UserDraft();
        draft.setTenantId(tenantId);
        draft.setAssetsId(assetsId);
        draft.setTitle(dto.getTitle());
        draft.setBody(dto.getBody());
        draft.setContentHash(DigestUtil.md5Hex(dto.getBody()));
        draft.setTargetLang(StringUtils.defaultString(dto.getTargetLang()));
        draft.setPersona(StringUtils.defaultString(dto.getPersona()));
        draft.setStatus(PushBizConstants.DRAFT_POLISHED);
        draft.setAiPromptSummary("");
        draft.setAiModel("");
        draft.setConfirmedBy(0);
        draft.setCreatedBy(userId);
        draft.setIsPublic(PushBizConstants.defaultIsPublic(dto.getIsPublic()));
        draft.setDeleteMark(PushBizConstants.NOT_DELETED);
        userDraftService.save(draft);
        return toVo(draft);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DraftVO generate(Integer id, DraftGenerateDTO dto) {
        UserDraft draft = requireOwnedDraft(id);
        assertEditable(draft);
        Tenant tenant = appUserContext.tenant();
        boolean chargeQuota = aiAppService.consumePlatformQuota(dto);
        if (chargeQuota) {
            try {
                quotaService.assertAiQuota(tenant.getId(), tenant);
            } catch (IllegalStateException e) {
                throw new AppBizException(AppErrorCodes.AI_QUOTA_EXCEEDED, e.getMessage());
            }
        }
        AiGeneratedContent generated = aiAppService.generateBody(draft, dto);
        if (generated == null || StringUtils.isBlank(generated.getBody())) {
            throw new AppBizException(AppErrorCodes.AI_GENERATE_FAILED, "AI 生成失败，未返回正文");
        }
        draft.setBody(generated.getBody());
        if (StringUtils.isNotBlank(generated.getTitle())) {
            draft.setTitle(generated.getTitle());
        }
        draft.setContentHash(DigestUtil.md5Hex(generated.getBody()));
        draft.setAiModel(StringUtils.defaultIfBlank(generated.getModelCode(), PushBizConstants.AI_DEEPSEEK));
        if (dto != null && StringUtils.isNotBlank(dto.getPersona())) {
            draft.setPersona(dto.getPersona().trim());
        }
        if (dto != null && (StringUtils.isNotBlank(dto.effectiveStyle()) || StringUtils.isNotBlank(dto.effectivePrompt()))) {
            String summary = "style=" + StringUtils.defaultString(dto.effectiveStyle());
            if (StringUtils.isNotBlank(dto.effectivePrompt())) {
                String custom = dto.effectivePrompt().trim();
                if (custom.length() > 80) {
                    custom = custom.substring(0, 80);
                }
                summary = summary + ";prompt=" + custom;
            }
            if (summary.length() > 512) {
                summary = summary.substring(0, 512);
            }
            draft.setAiPromptSummary(summary);
        }
        if (draft.getStatus() == null
                || draft.getStatus() == PushBizConstants.DRAFT_GENERATED
                || draft.getStatus() == PushBizConstants.DRAFT_POLISHED) {
            draft.setStatus(PushBizConstants.DRAFT_GENERATED);
        }
        userDraftService.updateById(draft);
        if (chargeQuota && !generated.isUsedOwnKey()) {
            quotaService.record(tenant.getId(), appUserContext.userId(), PushBizConstants.EVENT_AI_GENERATE,
                    draft.getId(), "draft", tenant, "ai generate");
        }
        return toVo(draft);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Integer id) {
        UserDraft draft = requireOwnedDraft(id);
        if (Integer.valueOf(PushBizConstants.DRAFT_PUBLISHED).equals(draft.getStatus())) {
            throw new IllegalStateException("已发布草稿不能取消");
        }
//        draft.setStatus(PushBizConstants.DRAFT_CANCELLED);
        draft.setDeleteMark(PushBizConstants.DELETED);
        userDraftService.updateById(draft);
    }

    @Override
    public UserDraft requireOwnedDraft(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("草稿ID不能为空");
        }
        UserDraft draft = userDraftService.getById(id);
        Integer tenantId = appUserContext.tenantId();
        if (draft == null || Integer.valueOf(PushBizConstants.DELETED).equals(draft.getDeleteMark())
                || !tenantId.equals(draft.getTenantId())) {
            throw new IllegalArgumentException("草稿不存在");
        }
        return draft;
    }

    @Override
    public DraftVO toVo(UserDraft draft) {
        DraftVO vo = new DraftVO();
        vo.setId(draft.getId());
        vo.setAssetsId(draft.getAssetsId());
        vo.setTitle(draft.getTitle());
        vo.setBody(draft.getBody());
        vo.setStatus(draft.getStatus());
        vo.setStatusName(statusName(draft.getStatus()));
        vo.setIsPublic(draft.getIsPublic());
        vo.setTargetLang(draft.getTargetLang());
        vo.setPersona(draft.getPersona());
        vo.setAiPromptSummary(draft.getAiPromptSummary());
        vo.setAiModel(draft.getAiModel());
        vo.setConfirmedBy(draft.getConfirmedBy());
        vo.setConfirmedTime(draft.getConfirmedTime());
        vo.setCreatedBy(draft.getCreatedBy());
        vo.setCreatedTime(draft.getCreatedTime());
        vo.setUpdatedTime(draft.getUpdatedTime());
        vo.setGenerated(StringUtils.isNotBlank(draft.getBody()));
        if (draft.getAssetsId() != null && draft.getAssetsId() > 0) {
            ContentAssets assets = contentAssetsService.getById(draft.getAssetsId());
            if (assets != null) {
                vo.setSourceTitle(assets.getTitle());
                vo.setSourceUrl(assets.getSourceUrl());
            }
        }
        return vo;
    }

    private void assertEditable(UserDraft draft) {
        if (Integer.valueOf(PushBizConstants.DRAFT_PUBLISHED).equals(draft.getStatus())
                || Integer.valueOf(PushBizConstants.DRAFT_CANCELLED).equals(draft.getStatus())) {
            throw new IllegalStateException("当前状态不可编辑");
        }
    }

    private String statusName(Integer status) {
        if (status == null) {
            return "";
        }
        switch (status) {
            case PushBizConstants.DRAFT_GENERATED:
                return "已生成";
            case PushBizConstants.DRAFT_POLISHED:
                return "已润色";
            case PushBizConstants.DRAFT_CONFIRMED:
                return "已确认";
            case PushBizConstants.DRAFT_SCHEDULED:
                return "已排期";
            case PushBizConstants.DRAFT_PUBLISHED:
                return "已发布";
            case PushBizConstants.DRAFT_CANCELLED:
                return "已取消";
            default:
                return String.valueOf(status);
        }
    }
}
