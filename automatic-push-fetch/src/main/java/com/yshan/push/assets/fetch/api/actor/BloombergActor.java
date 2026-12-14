package com.yshan.push.assets.fetch.api.actor;

import com.yshan.push.assets.entity.ContentSource;
import com.yshan.push.assets.fetch.FetchedItem;

import java.util.List;

public class BloombergActor extends ApifyActorService {
    @Override
    public String actorName() {
        return "xtracto~bloomberg-news-article-scraper";
    }

    @Override
    public List<FetchedItem> searchRecent(ContentSource source) {
        return null;
    }
}
