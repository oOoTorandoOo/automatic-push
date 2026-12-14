package com.yshan.push.assets.fetch.rss;

import lombok.Data;

/**
 * 一次内容源拉取的汇总。
 */
@Data
public class ContentFetchResult {

    private int inserted;

    private int successSources;

    private int failedSources;

    public void addInserted(int count) {
        this.inserted += count;
    }

    public void addSuccess() {
        this.successSources++;
    }

    public void addFailure() {
        this.failedSources++;
    }
}
