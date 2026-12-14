package com.yshan.push.assets.fetch;

import com.yshan.push.assets.entity.ContentSource;
import com.yshan.push.enums.SourceTypeEnum;

/**
 * 按来源类型拉取内容。RSS、官方 API、爬虫各有一个实现。
 */
public interface ContentFetcherSerivce {

    /**
     * 获取内容源类型
     *
     * @return 内容源类型
     */
    SourceTypeEnum sourceType();

    /**
     * 拉取该内容源的最新条目。
     */
    FetchSnapshot fetch(ContentSource source);
}
