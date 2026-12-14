package com.yshan.push.assets.fetch.rss;

import com.yshan.push.assets.entity.ContentSource;
import com.yshan.push.enums.ContentTypeEnum;
import com.yshan.push.enums.SourceTypeEnum;
import com.yshan.push.assets.fetch.ContentFetcherSerivce;
import com.yshan.push.assets.fetch.FetchSnapshot;
import com.yshan.push.assets.fetch.FetchedItem;

import com.yshan.push.http.SourceHttpProxy;
import com.yshan.push.translate.service.TranslateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * RSS / Atom 拉取。HTTP 与 XML 解析仍由 RssFeedClient 完成。
 */
@Component
public class RssContentFetcher implements ContentFetcherSerivce {

    @Autowired
    private RssFeedClient rssFeedClient;

    @Override
    public SourceTypeEnum sourceType() {
        return SourceTypeEnum.SOURCE_RSS;
    }

    @Override
    public FetchSnapshot fetch(ContentSource source) {
        if (source.getSourceUrl() == null || source.getSourceUrl().trim().isEmpty()) {
            throw new IllegalStateException("内容源地址为空");
        }
        RssFeedSnapshot snapshot = fetchFeed(source);
        FetchCursor cursor = FetchCursor.parse(source.getFetchCursor()).merge(snapshot.getEtag(), snapshot.getLastModified());
        if (snapshot.isNotModified()) {
            return FetchSnapshot.notModified(cursor.format(), ContentTypeEnum.RSS.name());
        }
        List<RssFeedEntry> rawEntries = snapshot.getEntries();
        List<FetchedItem> entries = new ArrayList<FetchedItem>(rawEntries == null ? 0 : rawEntries.size());
        if (rawEntries != null) {
            for (RssFeedEntry raw : rawEntries) {
                //RSS源的语言可能不准确，若内容源语言为中文，则使用内容源语言
                if (TranslateService.isChinese(source.getLanguage())) {
                    raw.setLanguage(source.getLanguage());
                }
                entries.add(toItem(raw));
            }
        }
        return FetchSnapshot.ok(entries, cursor.format(), ContentTypeEnum.RSS.name());
    }

    private RssFeedSnapshot fetchFeed(ContentSource source) {
        String sourceUrl = source.getSourceUrl().trim();
        if (!SourceHttpProxy.enabled(source.getIsProxy())) {
            return rssFeedClient.fetch(sourceUrl, source.getFetchCursor());
        }
        return rssFeedClient.fetch(sourceUrl, source.getFetchCursor(), null, null, 0, 0, null, false, true);
    }

    private FetchedItem toItem(RssFeedEntry raw) {
        FetchedItem item = new FetchedItem();
        item.setGuid(raw.getGuid());
        item.setLink(raw.getLink());
        item.setTitle(raw.getTitle());
        item.setSummary(raw.getSummary());
        item.setContent(raw.getContent());
        item.setAuthor(raw.getAuthor());
        item.setLanguage(raw.getLanguage());
        item.setTags(raw.getTags());
        item.setPublishedTime(raw.getPublishedTime());
        return item;
    }
}
