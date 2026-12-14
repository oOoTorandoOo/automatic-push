package com.yshan.push.assets.fetch;

import lombok.Data;

import java.util.Collections;
import java.util.List;

/**
 * 一次内容源拉取的结果。cursor 由对应拉取实现自己解释。
 */
@Data
public class FetchSnapshot {

    private boolean notModified;

    /**
     * 写回 tb_content_source.fetch_cursor 的值。
     */
    private String cursor;

    /**
     * 写入素材时使用的内容类型，对应 ContentTypeEnum。
     */
    private String contentType;

    private List<FetchedItem> entries = Collections.emptyList();

    public static FetchSnapshot notModified(String cursor, String contentType) {
        FetchSnapshot snapshot = new FetchSnapshot();
        snapshot.setNotModified(true);
        snapshot.setCursor(cursor);
        snapshot.setContentType(contentType);
        return snapshot;
    }

    public static FetchSnapshot ok(List<FetchedItem> entries, String cursor, String contentType) {
        FetchSnapshot snapshot = new FetchSnapshot();
        snapshot.setNotModified(false);
        snapshot.setEntries(entries == null ? Collections.<FetchedItem>emptyList() : entries);
        snapshot.setCursor(cursor);
        snapshot.setContentType(contentType);
        return snapshot;
    }
}
