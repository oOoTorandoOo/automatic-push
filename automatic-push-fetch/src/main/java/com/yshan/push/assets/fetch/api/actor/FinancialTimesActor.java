package com.yshan.push.assets.fetch.api.actor;

import com.yshan.push.assets.entity.ContentSource;
import com.yshan.push.assets.fetch.FetchedItem;

import java.util.List;

public class FinancialTimesActor extends ApifyActorService {
    @Override
    public String actorName() {
        return "xtracto~ft-scraper";
    }

    @Override
    public List<FetchedItem> searchRecent(ContentSource source) {
        return null;
    }
}
