package com.yshan.push.assets.fetch.api.actor;

import com.yshan.push.assets.entity.ContentSource;
import com.yshan.push.assets.fetch.FetchedItem;
import com.yshan.push.enums.XSearchChannelEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public abstract class ApifyActorService {

    public abstract String actorName();

    public abstract List<FetchedItem> searchRecent(ContentSource source);

}
