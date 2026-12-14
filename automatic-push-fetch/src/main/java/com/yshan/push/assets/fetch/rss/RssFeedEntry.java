package com.yshan.push.assets.fetch.rss;

import lombok.Data;

import java.util.Date;

/**
 * RSS/Atom 中的一条内容。
 */
@Data
public class RssFeedEntry {

    private String guid;

    private String link;

    private String title;

    private String summary;

    private String content;

    private String author;

    private String language;

    private String tags;

    private Date publishedTime;
}
