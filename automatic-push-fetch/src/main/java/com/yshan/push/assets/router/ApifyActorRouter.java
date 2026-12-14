package com.yshan.push.assets.router;

import com.yshan.push.assets.fetch.api.actor.ApifyActorService;
import com.yshan.push.assets.fetch.api.xchannel.XChannelService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class ApifyActorRouter {

    private final Map<String, ApifyActorService> actors;

    public ApifyActorRouter(List<ApifyActorService> actors) {
        this.actors = actors.stream()
                .collect(Collectors.toMap(f -> f.actorName(), Function.identity()));
    }

    public ApifyActorService get(String actorType) {
        ApifyActorService actorService = actors.get(actorType);
        if (actorService == null) {
            throw new IllegalStateException("未支持的X内容提供方：" + actorType);
        }
        return actorService;
    }

}
