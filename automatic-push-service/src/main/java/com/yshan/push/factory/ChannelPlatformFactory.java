package com.yshan.push.factory;

import com.yshan.push.channel.ChannelService;
import com.yshan.push.entity.ChannelPlatform;
import com.yshan.push.service.ChannelPlatformService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 按渠道编码分发到对应的 {@link ChannelService}。
 * 渠道是否可用以 tb_channel_platform 为准，工厂不写死渠道分支。
 */
@Component
public class ChannelPlatformFactory {

    private final Map<String, ChannelService> channels;
    private final ChannelPlatformService channelPlatformService;

    public ChannelPlatformFactory(List<ChannelService> channels, ChannelPlatformService channelPlatformService) {
        this.channelPlatformService = channelPlatformService;
        this.channels = channels.stream()
                .filter(service -> service != null && StringUtils.isNotBlank(service.platformCode()))
                .collect(Collectors.toMap(service -> service.platformCode().trim(), Function.identity()));
    }

    /**
     * 先确认编码在表中存在且启用、未删除，再用表内 platform_code 定位 Service。
     */
    public ChannelService get(String channelType) {
        String code = channelType == null ? "" : channelType.trim();
        if (StringUtils.isBlank(code)) {
            throw new IllegalStateException("未支持的渠道：" + channelType);
        }
        ChannelPlatform platform = channelPlatformService.requireAvailable(code);
        String storedCode = platform.getPlatformCode() == null ? "" : platform.getPlatformCode().trim();
        ChannelService service = channels.get(storedCode);
        if (service == null) {
            throw new IllegalStateException("未支持的渠道：" + storedCode);
        }
        return service;
    }
}
