package com.yshan.push.assets.router;

import com.yshan.push.assets.fetch.api.xchannel.XChannelService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * x内容拉取渠道路由
 */
@Component
public class XChannelRouter {

    private final Map<String, XChannelService> channels;

    public XChannelRouter(List<XChannelService> channels) {
        this.channels = channels.stream()
                .collect(Collectors.toMap(f -> f.channelType().getCode(), Function.identity()));
    }

    public XChannelService get(String channelType) {
        XChannelService channel = channels.get(channelType);
        if (channel == null) {
            throw new IllegalStateException("未支持的X内容提供方：" + channelType);
        }
        return channel;
    }

}
