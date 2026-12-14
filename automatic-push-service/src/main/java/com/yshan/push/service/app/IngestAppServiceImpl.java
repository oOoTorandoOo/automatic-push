package com.yshan.push.service.app;

import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.push.constants.PushBizConstants;
import com.yshan.push.assets.entity.ContentAssets;
import com.yshan.push.assets.entity.ContentSource;
import com.yshan.push.entity.IngestAssets;
import com.yshan.push.entity.UserDraft;
import com.yshan.push.assets.service.ContentAssetsService;
import com.yshan.push.assets.service.ContentSourceService;
import com.yshan.push.service.IngestAssetsService;
import com.yshan.push.service.UserDraftService;
import com.yshan.push.vo.DraftVO;
import com.yshan.push.assets.vo.ContentAssetVO;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class IngestAppServiceImpl implements IngestAppService {

    private static final int CONTENT_LENGTH = 200;

    private final AppUserContext appUserContext;
    private final ContentSourceService contentSourceService;
    private final ContentAssetsService contentAssetsService;
    private final IngestAssetsService ingestAssetsService;
    private final UserDraftService userDraftService;
    private final DraftAppService draftAppService;

    @Override
    public IPage<ContentAssetVO> pageAssets(Page page, Integer sourceId) {
        Integer tenantId = appUserContext.tenantId();
        Set<Integer> sourceIds = contentSourceService.visibleSourceIds(tenantId, sourceId);
        Page<ContentAssets> entityPage = new Page<ContentAssets>(page.getCurrent(), page.getSize());
        if (sourceIds.isEmpty()) {
            entityPage.setRecords(Collections.<ContentAssets>emptyList());
            entityPage.setTotal(0);
            return entityPage.convert(item -> toVo(item, tenantId, false));
        }
        Set<Integer> discarded = discardedAssetIds(tenantId);
        LambdaQueryWrapper<ContentAssets> wrapper = new LambdaQueryWrapper<ContentAssets>()
                .in(ContentAssets::getSourceId, sourceIds)
                .in(ContentAssets::getTenantId, Arrays.asList(PushBizConstants.SYSTEM_TENANT_ID, tenantId))
                .in(ContentAssets::getStatus,
                        Arrays.asList(PushBizConstants.ASSET_PENDING, PushBizConstants.ASSET_VALID))
                .eq(ContentAssets::getDeleteMark, PushBizConstants.NOT_DELETED)
                // .orderByDesc(ContentAssets::getFetchedTime)
                .orderByDesc(ContentAssets::getPublishedTime)
                .orderByDesc(ContentAssets::getId);
        if (!discarded.isEmpty()) {
            wrapper.notIn(ContentAssets::getId, discarded);
        }
        IPage<ContentAssets> raw = contentAssetsService.page(entityPage, wrapper);
        final Map<Integer, UserDraft> draftMap = selectedDrafts(tenantId, collectIds(raw.getRecords()));
        return raw.convert(item -> {
            ContentAssetVO vo = toVo(item, tenantId, false);
            UserDraft draft = draftMap.get(item.getId());
            vo.setSelected(draft != null);
            vo.setDraftId(draft == null ? null : draft.getId());
            return vo;
        });
    }

    @Override
    public ContentAssetVO detail(Integer assetsId) {
        Integer tenantId = appUserContext.tenantId();
        ContentAssets assets = getVisibleAsset(assetsId, tenantId);
        ContentAssetVO vo = toVo(assets, tenantId, true);
        UserDraft draft = findActiveDraft(tenantId, assetsId);
        vo.setSelected(draft != null);
        vo.setDraftId(draft == null ? null : draft.getId());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DraftVO select(Integer assetsId) {
        Integer tenantId = appUserContext.tenantId();
        Integer userId = appUserContext.userId();
        ContentAssets assets = getVisibleAsset(assetsId, tenantId);
        if (Integer.valueOf(PushBizConstants.INGEST_DISCARDED).equals(userIngestStatus(tenantId, assetsId))) {
            throw new IllegalStateException("该素材已被丢弃，不能再选入作品池");
        }
        UserDraft existing = findActiveDraft(tenantId, assetsId);
        if (existing != null) {
            throw new IllegalStateException("该素材已选入作品池");
        }
        upsertUserIngest(tenantId, userId, assetsId, PushBizConstants.INGEST_PENDING);

        UserDraft draft = new UserDraft();
        draft.setTenantId(tenantId);
        draft.setAssetsId(assetsId);
        draft.setTitle(StringUtils.defaultString(assets.getTitle()));
        draft.setBody("");
        draft.setContentHash(DigestUtil.md5Hex(""));
        draft.setTargetLang("");
        draft.setPersona("");
        draft.setStatus(PushBizConstants.DRAFT_GENERATED);
        draft.setAiPromptSummary("");
        draft.setAiModel("");
        draft.setConfirmedBy(0);
        draft.setConfirmedTime(null);
        draft.setCreatedBy(userId);
        draft.setIsPublic(PushBizConstants.defaultIsPublic(null));
        draft.setDeleteMark(PushBizConstants.NOT_DELETED);
        userDraftService.save(draft);
        return draftAppService.detail(draft.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void discard(Integer assetsId) {
        Integer tenantId = appUserContext.tenantId();
        Integer userId = appUserContext.userId();
        getVisibleAsset(assetsId, tenantId);
        upsertUserIngest(tenantId, userId, assetsId, PushBizConstants.INGEST_DISCARDED);
    }

    private ContentAssets getVisibleAsset(Integer assetsId, Integer tenantId) {
        if (assetsId == null) {
            throw new IllegalArgumentException("素材ID不能为空");
        }
        ContentAssets assets = contentAssetsService.getById(assetsId);
        if (assets == null || Integer.valueOf(PushBizConstants.DELETED).equals(assets.getDeleteMark())) {
            throw new IllegalArgumentException("素材不存在");
        }
        if (Integer.valueOf(PushBizConstants.ASSET_INVALID).equals(assets.getStatus())) {
            throw new IllegalArgumentException("素材已失效");
        }
        Integer assetTenant = assets.getTenantId() == null ? PushBizConstants.SYSTEM_TENANT_ID : assets.getTenantId();
        if (!Integer.valueOf(PushBizConstants.SYSTEM_TENANT_ID).equals(assetTenant) && !tenantId.equals(assetTenant)) {
            throw new IllegalArgumentException("无权查看该素材");
        }
        Set<Integer> visible = contentSourceService.visibleSourceIds(tenantId, assets.getSourceId());
        if (assets.getSourceId() == null || assets.getSourceId() == 0 || !visible.contains(assets.getSourceId())) {
            throw new IllegalArgumentException("无权查看该素材");
        }
        return assets;
    }

    private Set<Integer> discardedAssetIds(Integer tenantId) {
        List<IngestAssets> list = ingestAssetsService.list(new LambdaQueryWrapper<IngestAssets>()
                .eq(IngestAssets::getTenantId, tenantId)
                .eq(IngestAssets::getStatus, PushBizConstants.INGEST_DISCARDED)
                .eq(IngestAssets::getDeleteMark, PushBizConstants.NOT_DELETED));
        Set<Integer> ids = new HashSet<Integer>();
        for (IngestAssets item : list) {
            if (item.getAssetsId() != null) {
                ids.add(item.getAssetsId());
            }
        }
        return ids;
    }

    private Integer userIngestStatus(Integer tenantId, Integer assetsId) {
        IngestAssets state = findUserIngest(tenantId, assetsId);
        return state == null ? PushBizConstants.INGEST_PENDING : state.getStatus();
    }

    private IngestAssets findUserIngest(Integer tenantId, Integer assetsId) {
        return ingestAssetsService.getOne(new LambdaQueryWrapper<IngestAssets>()
                .eq(IngestAssets::getTenantId, tenantId)
                .eq(IngestAssets::getAssetsId, assetsId)
                .eq(IngestAssets::getDeleteMark, PushBizConstants.NOT_DELETED)
                .last("limit 1"), false);
    }

    private void upsertUserIngest(Integer tenantId, Integer userId, Integer assetsId, int status) {
        IngestAssets state = findUserIngest(tenantId, assetsId);
        if (state == null) {
            state = new IngestAssets();
            state.setTenantId(tenantId);
            state.setAssetsId(assetsId);
            state.setStatus(status);
            state.setCreatedBy(userId);
            state.setDeleteMark(PushBizConstants.NOT_DELETED);
            ingestAssetsService.save(state);
        } else {
            state.setStatus(status);
            ingestAssetsService.updateById(state);
        }
    }

    private UserDraft findActiveDraft(Integer tenantId, Integer assetsId) {
        return userDraftService.getOne(new LambdaQueryWrapper<UserDraft>()
                .eq(UserDraft::getTenantId, tenantId)
                .eq(UserDraft::getAssetsId, assetsId)
                .eq(UserDraft::getDeleteMark, PushBizConstants.NOT_DELETED)
                .ne(UserDraft::getStatus, PushBizConstants.DRAFT_CANCELLED)
                .orderByDesc(UserDraft::getId)
                .last("limit 1"), false);
    }

    private Map<Integer, UserDraft> selectedDrafts(Integer tenantId, List<Integer> assetIds) {
        Map<Integer, UserDraft> map = new HashMap<Integer, UserDraft>();
        if (assetIds == null || assetIds.isEmpty()) {
            return map;
        }
        List<UserDraft> drafts = userDraftService.list(new LambdaQueryWrapper<UserDraft>()
                .eq(UserDraft::getTenantId, tenantId)
                .in(UserDraft::getAssetsId, assetIds)
                .eq(UserDraft::getDeleteMark, PushBizConstants.NOT_DELETED)
                .ne(UserDraft::getStatus, PushBizConstants.DRAFT_CANCELLED)
                .orderByDesc(UserDraft::getId));
        for (UserDraft draft : drafts) {
            if (draft.getAssetsId() != null && !map.containsKey(draft.getAssetsId())) {
                map.put(draft.getAssetsId(), draft);
            }
        }
        return map;
    }

    private List<Integer> collectIds(List<ContentAssets> records) {
        List<Integer> ids = new ArrayList<Integer>();
        if (records == null) {
            return ids;
        }
        for (ContentAssets item : records) {
            ids.add(item.getId());
        }
        return ids;
    }

    private ContentAssetVO toVo(ContentAssets assets, Integer tenantId, boolean includeContent) {
        ContentAssetVO vo = new ContentAssetVO();
        vo.setAssetsId(assets.getId());
        vo.setSourceId(assets.getSourceId());
        vo.setTitle(assets.getTitle());
        vo.setSummary(assets.getSummary());
        if (includeContent) {
            vo.setContent(assets.getContent());
        } else {
            if(assets.getType() == 1) {//帖文类型，只获取文章内容
                // 设置字数长度
                String content = assets.getContent();
                if (content != null && content.length() > CONTENT_LENGTH) {
                    vo.setContent(content.substring(0, CONTENT_LENGTH));
                } else {
                    vo.setContent(content);
                }
            }
        }
        vo.setContentType(assets.getContentType());
        vo.setSourceUrl(assets.getSourceUrl());
        vo.setAuthorName(assets.getAuthorName());
        vo.setLanguage(assets.getLanguage());
        vo.setTags(assets.getTags());
        vo.setLikeCount(assets.getLikeCount());
        vo.setRetweetCount(assets.getRetweetCount());
        vo.setReplyCount(assets.getReplyCount());
        vo.setPublishedTime(assets.getPublishedTime());
        vo.setFetchedTime(assets.getFetchedTime());
        vo.setType(assets.getType());
        vo.setIngestStatus(userIngestStatus(tenantId, assets.getId()));
        if (assets.getSourceId() != null) {
            ContentSource source = contentSourceService.getById(assets.getSourceId());
            if (source != null) {
                vo.setSourceName(source.getSourceName());
            }
        }
        return vo;
    }
}
