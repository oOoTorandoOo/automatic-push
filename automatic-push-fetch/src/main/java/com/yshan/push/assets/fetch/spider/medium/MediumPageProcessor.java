package com.yshan.push.assets.fetch.spider.medium;

import us.codecraft.webmagic.Page;
import us.codecraft.webmagic.Site;
import us.codecraft.webmagic.processor.PageProcessor;

public class MediumPageProcessor implements PageProcessor {

    private final Site site = Site.me()
            .setRetryTimes(3)
            .setSleepTime(1000)
            .setTimeOut(60000)
            .setCharset("UTF-8")
            .setUserAgent("Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 "
                    + "(KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36");

    @Override
    public void process(Page page) {

    }

    @Override
    public Site getSite() {
        return PageProcessor.super.getSite();
    }
}
