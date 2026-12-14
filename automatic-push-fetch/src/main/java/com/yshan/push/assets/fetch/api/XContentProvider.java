package com.yshan.push.assets.fetch.api;

import com.alibaba.fastjson.JSONObject;
import com.yshan.push.assets.router.XChannelRouter;
import com.yshan.push.assets.entity.ContentSource;
import com.yshan.push.enums.XSearchChannelEnum;
import com.yshan.push.enums.ContentTypeEnum;
import com.yshan.push.enums.ProviderTypeEnum;
import com.yshan.push.assets.fetch.ContentProviderSerivce;
import com.yshan.push.assets.fetch.FetchSnapshot;
import com.yshan.push.assets.fetch.FetchedItem;
import com.yshan.push.utils.PushUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * X 热帖拉取。provider 填渠道编码即可切换接口：Official、Sorsa、TweetAPI、Twexapi、TwitterAPI、Apify。
 * provider 仍为 X 时，用 source_config.channel 指定渠道，缺省走 Sorsa。
 * source_config 示例：{"channel":"Twexapi","query":"lang:zh min_faves:300 -filter:retweets","order":"latest"}
 */
@Slf4j
@Component
public class XContentProvider extends ContentProviderSerivce {


    @Autowired
    private XChannelRouter xChannelFactory;

    @Override
    public ProviderTypeEnum providerType() {
        return ProviderTypeEnum.PROVIDER_X;
    }

    @Override
    public FetchSnapshot fetch(ContentSource source) {

        String channel = channelCode(source);
        List<FetchedItem> entries = xChannelFactory.get(channel).searchRecent(source);
        if (entries == null || entries.isEmpty()) {
            log.info("X 搜索无帖文，源id={}，渠道={}", source.getId(), channel);
            return FetchSnapshot.notModified(source.getFetchCursor(), ContentTypeEnum.HTML.name());
        }
        String cursor = source.getFetchCursor();
        if (!CollectionUtils.isEmpty(entries)) {
            // guid是以x:id开头的，所以要截取x:
            String itemGuid = entries.get(0).getGuid();
            cursor = itemGuid.substring(1);
        }

        log.info("X 拉取完成，源id={}，渠道={}，帖文{}条", source.getId(), channel, Integer.valueOf(entries.size()));
        return FetchSnapshot.ok(entries, cursor, ContentTypeEnum.HTML.name());
    }

    /**
     * 渠道优先取 source_config.channel。provider 本身是渠道编码时直接用它；provider 为 X 且未指定渠道时走 Sorsa。
     *
     * @param source 内容源
     * @return 渠道路由编码
     */
    private String channelCode(ContentSource source) {
        JSONObject config = readConfig(source);
        String channel = PushUtils.trimToNull(config.getString("channel"));
        if (channel != null) {
            return channel;
        }
        String provider = PushUtils.trimToNull(source.getProvider());
        if (provider == null || ProviderTypeEnum.PROVIDER_X.getCode().equalsIgnoreCase(provider)) {
            return XSearchChannelEnum.SORSA.getCode();
        }
        return provider;
    }

}
