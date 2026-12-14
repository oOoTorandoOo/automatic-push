package com.yshan.push.assets.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.common.core.service.impl.BaseServiceImpl;
import com.yshan.common.security.util.SecurityUtils;
import com.yshan.push.assets.entity.ContentAssets;
import com.yshan.push.assets.entity.ContentSource;
import com.yshan.push.assets.fetch.FetchSnapshot;
import com.yshan.push.assets.fetch.FetchedItem;
import com.yshan.push.constants.PushBizConstants;
import com.yshan.push.assets.router.ContentFetcherRouter;
import com.yshan.push.assets.fetch.rss.ContentFetchResult;
import com.yshan.push.assets.mapper.ContentAssetsMapper;
import com.yshan.push.assets.param.ContentAssetsParam;
import com.yshan.push.assets.service.ContentAssetsService;
import com.yshan.push.assets.service.ContentSourceService;
import com.yshan.push.translate.service.TranslateDispatchService;
import com.yshan.push.translate.service.TranslateService;
import com.yshan.push.utils.HtmlUtils;
import com.yshan.push.assets.vo.ContentAssetVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

/**
 * 从启用的内容源增量拉取文章，写入待选内容池。按 sourceType 选择拉取实现。
 */
@Slf4j
@Service
public class ContentAssetsServiceImpl extends BaseServiceImpl<ContentAssetsMapper, ContentAssets>
        implements ContentAssetsService {

    private static final int SOURCE_ENABLED = 1;
    private static final int NOT_DELETED = 0;
    private static final int ASSET_PENDING = 0;
    private static final int ASSET_VALID = 1;
    private static final int FETCH_SUCCESS = 1;
    private static final int FETCH_FAIL = 2;
    private static final int ITEM_PENDING = 0;
    private static final int DEFAULT_INTERVAL_MIN = 30;

    @Autowired
    private ContentSourceService contentSourceService;

    @Autowired
    private ContentAssetsMapper contentAssetsMapper;

    @Autowired
    private ContentFetcherRouter contentFetcherFactory;

    @Autowired
    private TranslateDispatchService translateDispatchService;

    @Override
    public boolean create(ContentAssets record) {
        return this.save(record);
    }

    @Override
    public boolean update(ContentAssets record) {
        return this.updateById(record);
    }

    /**
     * 删除素材，逻辑删除
     * 
     * @param id
     * @return
     */
    @Override
    public int deleteById(Integer id) {

        ContentAssets contentAssets = getById(id);
        if (contentAssets == null) {
            return 0;
        }
        contentAssets.setDeleteMark(1);
        return contentAssetsMapper.updateById(contentAssets);
    }

    @Override
    public void deleteAll(List<Integer> ids) {
        for (Integer id : ids) {
            deleteById(id);
        }
    }

//    @Override
//    public List<ContentAssets> getListByParam(ContentAssetsParam contentAssetsParam) {
//        // sourceIds 转list
//        List<Integer> sourceIdList = contentAssetsParam.getSourceIds();
//
//        LambdaQueryWrapper<ContentAssets> wrapper = new LambdaQueryWrapper<ContentAssets>()
//                .in(ContentAssets::getSourceId, sourceIdList)
//                .in(ContentAssets::getStatus, Arrays.asList(ASSET_PENDING, ASSET_VALID))
//                .eq(ContentAssets::getDeleteMark, NOT_DELETED)
//                // .orderByDesc(ContentAssets::getFetchedTime)
//                .orderByDesc(ContentAssets::getPublishedTime)
//                .orderByDesc(ContentAssets::getId);
//
//        Page page = setPageParam(contentAssetsParam);
//
//        IPage<ContentAssets> assetsIPage = contentAssetsMapper.selectPage(page, wrapper);
//        return assetsIPage.getRecords();
//
//    }

    /**
     * 拉取所有可用源的数据
     * 
     * @return
     */
    @Override
    public ContentFetchResult fetchDueSources() {
        List<ContentSource> sources = listEnabled(null);
        ContentFetchResult result = new ContentFetchResult();
        for (ContentSource source : sources) {
            if (!isDue(source)) {
                continue;
            }
            pull(source, result);
        }
        log.info("内容源定时拉取结束，新增{}条，成功源{}个，失败源{}个",
                result.getInserted(), result.getSuccessSources(), result.getFailedSources());
        return result;
    }

    @Override
    public ContentFetchResult fetchSource(Integer sourceId) {
        if (sourceId == null) {
            throw new IllegalArgumentException("内容源ID不能为空");
        }
        List<ContentSource> sources = listEnabled(sourceId);
        if (sources.isEmpty()) {
            throw new IllegalArgumentException("内容源不存在或已停用：" + sourceId);
        }
        ContentSource source = sources.get(0);
        ContentFetchResult result = new ContentFetchResult();
        try {
            result.addInserted(fetchOne(source));
            result.addSuccess();
        } catch (RuntimeException ex) {
            markFailed(source, ex);
            throw ex;
        }
        return result;
    }

    private void pull(ContentSource source, ContentFetchResult result) {
        try {
            result.addInserted(fetchOne(source));
            result.addSuccess();
        } catch (Exception ex) {
            result.addFailure();
            log.warn("内容源拉取失败，id={}，name={}，url={}", source.getId(), source.getSourceName(), source.getSourceUrl(), ex);
            markFailed(source, ex);
        }
    }

    /**
     * 拉取订阅源的数据并入库
     * 
     * @param source
     * @return
     */
    private int fetchOne(ContentSource source) {
//        if (contentSourceEnricher != null) {
//            contentSourceEnricher.enrich(source);
//        }
        /**
         * 拉取文章数据
         */
        FetchSnapshot snapshot = contentFetcherFactory.get(source.getSourceType()).fetch(source);
        int inserted = 0;
        if (!snapshot.isNotModified()) {
            // 入库
            inserted = saveEntries(source, snapshot);
        }
        markSuccess(source, snapshot.getCursor());
        log.info("内容源拉取成功，id={}，name={}，type={}，未变化={}，新增={}",
                source.getId(), source.getSourceName(), source.getSourceType(), snapshot.isNotModified(), inserted);
        return inserted;
    }

    // private int fetchBySourceUrl(String sourceUrl) {
    // if (StringUtils.isBlank(sourceUrl)) {
    // throw new IllegalStateException("内容源地址为空");
    // }
    // RssFeedSnapshot snapshot = rssFeedClient.fetch(sourceUrl.trim(), "");
    // FetchCursor cursor =
    // FetchCursor.parse(source.getFetchCursor()).merge(snapshot.getEtag(),
    // snapshot.getLastModified());
    // int inserted = 0;
    // if (!snapshot.isNotModified()) {
    // inserted = saveEntries(source, snapshot.getEntries());
    // }
    // markSuccess(source, cursor.format());
    // log.info("内容源拉取成功，id={}，name={}，未变化={}，新增={}",
    // source.getId(), source.getSourceName(), snapshot.isNotModified(), inserted);
    // return inserted;
    // }

    private int saveEntries(ContentSource source, FetchSnapshot snapshot) {
        List<FetchedItem> entries = snapshot.getEntries();
        if (CollectionUtil.isEmpty(entries)) {
            return 0;
        }
        try {
            /**
             * 去除重复的记录
             */
            List<FetchedItem> saveEntryList = new ArrayList<>();
            for (FetchedItem entry : entries) {
                String itemUid = itemUid(entry);
                String contentHash = contentHash(itemUid, entry.getOrginl(), entry.getLink());
                entry.setContentHash(contentHash);
//            String contentHash = contentHash(entry.getGuid(), entry.getAuthor(), entry.getLink());
                if (!hashExistsByContentHash(itemUid, contentHash)) {
                    log.info("内容源拉取重复，从list中移除，itemUid={}，contentHash={}", entry.getGuid(), contentHash);
                    saveEntryList.add(entry);
                }
            }
            if(CollectionUtil.isEmpty(saveEntryList)) {
                log.info("本次无入库的素材，素材源{}，拉取素材 {} 条，入库 0 条", source.getSourceName(), entries.size());
            }

            /**
             * 返回的数据，时间最新排在list第一个
             * 所以需要把list 倒序，保证时间最早的排在list第一个
             */
            Collections.reverse(saveEntryList);

            /**
             * 翻译
             */
            if(source.getIsTranslate() == 1) {
                translateEntries(saveEntryList);
            }

            String contentType = firstNonBlank(snapshot.getContentType(), "RSS");
            // Set<String> existingUids = loadExistingUids(source);
//        Set<String> batchHashes = new HashSet<String>();
            Set<String> existingHashes = new HashSet<String>();
            Set<String> batchUids = new HashSet<String>();
            int inserted = 0;
            LocalDateTime now = LocalDateTime.now();
            for (FetchedItem entry : saveEntryList) {
                String itemUid = itemUid(entry);
                // if (!batchUids.add(itemUid) || existingUids.contains(itemUid)) {
                if (!batchUids.add(itemUid)) {
                    continue;
                }
                String plainContent = firstNonBlank(entry.getContent(), entry.getSummary());
                if ("HTML".equalsIgnoreCase(contentType)) {
                    plainContent = HtmlUtils.paragraphs(plainContent);
                }

                ContentAssets item = new ContentAssets();
                item.setTenantId(source.getTenantId());
                item.setSourceId(source.getId());
                item.setItemUid(itemUid);
                String contentHash = entry.getContentHash();
                if(StringUtils.isBlank(contentHash)) {
                    contentHash = contentHash(itemUid, entry.getOrginl(), entry.getLink());
                }
                item.setContentHash(contentHash);

                item.setTitle(limit(firstNonBlank(entry.getTitle(), ""), 256));
                item.setSummary(limit(entry.getSummary(), 1024));
                item.setContent(plainContent);
                item.setOrginl(entry.getOrginl());
                item.setContentType(contentType);
                item.setSourceUrl(limit(firstNonBlank(entry.getLink(), entry.getGuid()), 512));
                item.setAuthorId(entry.getUsername());
                item.setAuthorName(limit(firstNonBlank(entry.getAuthor(), source.getSourceName()), 120));
                item.setLanguage(limit(entry.getLanguage(), 16));
//            item.setTags(limit(entry.getTags(), 256));
                item.setTags(source.getTags());
                item.setLikeCount(entry.getLikeCount());
                item.setReplyCount(entry.getReplyCount());
                item.setRetweetCount(entry.getRetweetCount());
                item.setPublishedTime(toLocalDateTime(entry.getPublishedTime()));
                item.setFetchedTime(now);
                item.setStatus(ITEM_PENDING);
                item.setCreatedTime(now);
                item.setUpdatedTime(now);
                item.setDeleteMark(NOT_DELETED);
                item.setType(entry.getType());
                try {
                    this.save(item);
                    inserted++;
                    // existingUids.add(itemUid);
                    existingHashes.add(contentHash);
                } catch (DuplicateKeyException ex) {
                    log.info("素材已存在，跳过，tenantId={}，sourceId={}，itemUid={}", source.getTenantId(), source.getId(), itemUid);
                    // existingUids.add(itemUid);
                }
            }
            return inserted;
        } catch (Exception e) {
            log.info("素材 {} 入库异常:{}", source.getSourceName(), e.getMessage());
            e.printStackTrace();
            return 0;
        }

    }

    /**
     * 入库前把英文译成中文的标题和正文合并翻译。
     * 提供方已经译过的条目语言为 zh，这里会跳过。失败时保留原文。
     */
    private void translateEntries(List<FetchedItem> entries) {
        Map<String, String> pending = new LinkedHashMap<String, String>();
        for (int i = 0; i < entries.size(); i++) {
            FetchedItem entry = entries.get(i);
            if (TranslateService.isChinese(entry.getLanguage())) {
                continue;
            }

//            String content = firstNonBlank(entry.getContent(), entry.getSummary());
            String content = firstNonBlank(entry.getPlainText(), entry.getContent(), entry.getSummary());
            if (!content.isEmpty()) {
                pending.put("c:" + i, content);
            }
            String title = firstNonBlank(entry.getTitle());
            if (!title.isEmpty() && !title.equals(content)) {
                pending.put("t:" + i, title);
            }
        }
        if (pending.isEmpty()) {
            return;
        }
        Map<String, String> translated = translateDispatchService.translate(pending);
        for (int i = 0; i < entries.size(); i++) {
            FetchedItem entry = entries.get(i);
            String newContent = translated.get("c:" + i); // 翻译后的译文
            String newTitle = translated.get("t:" + i);
            if (newContent == null && newTitle == null) {
                continue;
            }
            if (firstNonBlank(entry.getOrginl()).isEmpty()) {
                entry.setOrginl(entry.getContent());
            }

            /**
             * 翻译后的纯文本，拼接到原文中，保留原文的格式和图片等内容
             */
            if (newContent != null && !newContent.equals(entry.getPlainText())) {
                // item.setContent(replacePlainParagraph(item.getContent(), article));
                entry.setContent(HtmlUtils.toHtml(newContent, entry.getMediaRefs()));
//                entry.setContent(newContent);
                entry.setLanguage("zh");
            }
            if (newTitle != null && !newTitle.equals(entry.getTitle())) {
                String oldTitle = entry.getTitle();
                entry.setTitle(newTitle);
                if (oldTitle != null && oldTitle.equals(entry.getSummary())) {
                    entry.setSummary(newTitle);
                }
                entry.setLanguage("zh");
            }
        }
    }

    private Set<String> loadExistingUids(ContentSource source) {
        List<ContentAssets> existing = this.list(new LambdaQueryWrapper<ContentAssets>()
                .select(ContentAssets::getItemUid)
                .eq(ContentAssets::getTenantId, source.getTenantId())
                .eq(ContentAssets::getSourceId, source.getId())
                .eq(ContentAssets::getDeleteMark, NOT_DELETED));
        Set<String> uids = new HashSet<String>();
        for (ContentAssets item : existing) {
            if (item.getItemUid() != null) {
                uids.add(item.getItemUid());
            }
        }
        return uids;
    }

    private boolean hashExists(Integer tenantId, String contentHash, Set<String> knownHashes) {
        if (knownHashes.contains(contentHash)) {
            return true;
        }
        long count = this.count(new LambdaQueryWrapper<ContentAssets>()
                .eq(ContentAssets::getTenantId, tenantId)
                .eq(ContentAssets::getContentHash, contentHash)
                .eq(ContentAssets::getDeleteMark, NOT_DELETED));
        if (count > 0) {
            knownHashes.add(contentHash);
            return true;
        }
        return false;
    }

    private boolean hashExistsByContentHash(String itemUid, String contentHash) {
        long count = this.count(new LambdaQueryWrapper<ContentAssets>()
                .eq(ContentAssets::getContentHash, contentHash)
                .eq(ContentAssets::getItemUid, itemUid)
        );
        if (count > 0) {
            return true;
        }
        return false;
    }

    private List<ContentSource> listEnabled(Integer sourceId) {
        return contentSourceService.list(new LambdaQueryWrapper<ContentSource>()
                .eq(ContentSource::getDeleteMark, NOT_DELETED)
                .eq(ContentSource::getStatus, SOURCE_ENABLED)
                .eq(sourceId != null, ContentSource::getId, sourceId)
                .orderByAsc(ContentSource::getId));
    }

    private boolean isDue(ContentSource source) {
        if (source.getLastFetchTime() == null) {
            return true;
        }
        int interval = source.getFetchIntervalMin() == null || source.getFetchIntervalMin() <= 0
                ? DEFAULT_INTERVAL_MIN
                : source.getFetchIntervalMin();
        return !source.getLastFetchTime().plusMinutes(interval).isAfter(LocalDateTime.now());
    }

    private void markSuccess(ContentSource source, String cursor) {
        source.setLastFetchTime(LocalDateTime.now());
        source.setLastFetchStatus(FETCH_SUCCESS);
        source.setLastErrorMsg("");
        source.setFetchCursor(cursor == null ? "" : cursor);
        source.setUpdatedTime(LocalDateTime.now());
        contentSourceService.updateById(source);
    }

    private void markFailed(ContentSource source, Exception ex) {
        try {
            ContentSource update = new ContentSource();
            update.setId(source.getId());
            update.setLastFetchTime(LocalDateTime.now());
            update.setLastFetchStatus(FETCH_FAIL);
            update.setLastErrorMsg(limit(ex.getMessage(), 512));
            update.setUpdatedTime(LocalDateTime.now());
            contentSourceService.updateById(update);
        } catch (Exception updateEx) {
            log.error("回写内容源失败状态出错，id={}", source.getId(), updateEx);
        }
    }

    private String itemUid(FetchedItem entry) {
        String raw = firstNonBlank(entry.getGuid(), entry.getLink());
        if (raw.isEmpty()) {
            raw = DigestUtil.sha256Hex(nullToEmpty(entry.getTitle()) + "\n" + String.valueOf(entry.getPublishedTime()));
        }
        if (raw.length() <= 128) {
            return raw;
        }
        return DigestUtil.sha256Hex(raw);
    }

    private String contentHash(String content, String link) {
        String basis = nullToEmpty(link).trim() + "\n" + nullToEmpty(content).trim();
        return DigestUtil.sha256Hex(basis);
    }

    private String contentHash(String title, String content, String link) {
        String basis = nullToEmpty(title).trim() + "\n" + nullToEmpty(content).trim();
        if (basis.trim().isEmpty()) {
            basis = nullToEmpty(link);
        }
        return DigestUtil.sha256Hex(basis);
    }

    private LocalDateTime toLocalDateTime(Date date) {
        if (date == null) {
            return null;
        }
        return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
    }

    private String firstNonBlank(String... values) {
        if (values == null) {
            return "";
        }
        for (String value : values) {
            if (value != null && !value.trim().isEmpty()) {
                return value.trim();
            }
        }
        return "";
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private String limit(String value, int max) {
        if (value == null) {
            return "";
        }
        String trimmed = value.trim();
        if (trimmed.length() <= max) {
            return trimmed;
        }
        return trimmed.substring(0, max);
    }

    @Override
    public IPage<ContentAssetVO> getListByParam(ContentAssetsParam param) {
        Integer tenantId = SecurityUtils.getTenantId();
        if(tenantId != null) {
            param.setTenantId(tenantId);
        }
        Page page = setPageParam(param);
        return contentAssetsMapper.selectContentAssets(page, param);
    }

    @Override
    public IPage<ContentAssetVO> pageAssets(Page page, Integer sourceId) {
        Integer tenantId = SecurityUtils.getTenantId();
        Set<Integer> sourceIds = contentSourceService.visibleSourceIds(tenantId, sourceId);
        Page<ContentAssets> entityPage = new Page<ContentAssets>(page.getCurrent(), page.getSize());
        if (sourceIds.isEmpty()) {
            entityPage.setRecords(Collections.<ContentAssets>emptyList());
            entityPage.setTotal(0);
            return entityPage.convert(item -> toVo(item, tenantId, false));
        }
        LambdaQueryWrapper<ContentAssets> wrapper = new LambdaQueryWrapper<ContentAssets>()
                .in(ContentAssets::getSourceId, sourceIds)
                .in(ContentAssets::getTenantId, Arrays.asList(PushBizConstants.SYSTEM_TENANT_ID, tenantId))
                .in(ContentAssets::getStatus, Arrays.asList(PushBizConstants.ASSET_PENDING, PushBizConstants.ASSET_VALID))
                .eq(ContentAssets::getDeleteMark, PushBizConstants.NOT_DELETED)
//                .orderByDesc(ContentAssets::getFetchedTime)
                .orderByDesc(ContentAssets::getPublishedTime)
                .orderByDesc(ContentAssets::getId);

        IPage<ContentAssets> raw = this.page(entityPage, wrapper);
        return raw.convert(item -> {
            ContentAssetVO vo = toVo(item, tenantId, false);
            return vo;
        });
    }

    public ContentAssetVO toVo(ContentAssets assets, Integer tenantId, boolean includeContent) {
        ContentAssetVO vo = new ContentAssetVO();
        vo.setAssetsId(assets.getId());
        vo.setSourceId(assets.getSourceId());
        vo.setTitle(assets.getTitle());
        vo.setSummary(assets.getSummary());
        if (includeContent) {
            vo.setContent(assets.getContent());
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
//        vo.setIngestStatus(userIngestStatus(tenantId, assets.getId()));
        if (assets.getSourceId() != null) {
            ContentSource source = contentSourceService.getById(assets.getSourceId());
            if (source != null) {
                vo.setSourceName(source.getSourceName());
            }
        }
        return vo;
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

}
