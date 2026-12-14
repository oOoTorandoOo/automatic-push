package com.yshan.push.assets.router;

import com.yshan.push.assets.fetch.ContentProviderSerivce;
import com.yshan.push.enums.XSearchChannelEnum;
import com.yshan.push.enums.ProviderTypeEnum;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class ContentProviderRouter {
    private final Map<String, ContentProviderSerivce> providers;

    public ContentProviderRouter(List<ContentProviderSerivce> providers) {
        this.providers = providers.stream()
                .collect(Collectors.toMap(f -> f.providerType().getCode(), Function.identity()));
    }

    /**
     * 按 provider 取内容提供方。X 的各家接口（Sorsa、Official、TweetAPI 等）都落到 X 提供方，再由渠道路由细分。
     *
     * @param providerType 内容源上的 provider
     * @return 对应的提供方
     */
    public ContentProviderSerivce get(String providerType) {
        ContentProviderSerivce provider = providers.get(providerType);
        if (provider != null) {
            return provider;
        }
        if (xChannel(providerType)) {
            ContentProviderSerivce xProvider = providers.get(ProviderTypeEnum.PROVIDER_X.getCode());
            if (xProvider != null) {
                return xProvider;
            }
        }
        throw new IllegalStateException("未支持的内容提供方：" + providerType);
    }

    private boolean xChannel(String providerType) {
        if (providerType == null) {
            return false;
        }
        if (ProviderTypeEnum.PROVIDER_X.getCode().equalsIgnoreCase(providerType)) {
            return true;
        }
        XSearchChannelEnum[] types = XSearchChannelEnum.values();
        for (int i = 0; i < types.length; i++) {
            if (types[i].getCode().equalsIgnoreCase(providerType)) {
                return true;
            }
        }
        return false;
    }

}
