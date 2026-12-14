package com.yshan.push.assets.fetch.rss;

import lombok.Data;

import java.util.Collections;
import java.util.List;

/**
 * 一次 RSS 拉取的结果。
 */
@Data
public class RssFeedSnapshot {

    private boolean notModified;

    private String etag;

    private String lastModified;

    private List<RssFeedEntry> entries = Collections.emptyList();

    public static RssFeedSnapshot notModified(String etag, String lastModified) {
        RssFeedSnapshot snapshot = new RssFeedSnapshot();
        snapshot.setNotModified(true);
        snapshot.setEtag(etag);
        snapshot.setLastModified(lastModified);
        return snapshot;
    }

    public static RssFeedSnapshot ok(List<RssFeedEntry> entries, String etag, String lastModified) {
        RssFeedSnapshot snapshot = new RssFeedSnapshot();
        snapshot.setNotModified(false);
        snapshot.setEntries(entries == null ? Collections.<RssFeedEntry>emptyList() : entries);
        snapshot.setEtag(etag);
        snapshot.setLastModified(lastModified);
        return snapshot;
    }
}
