package com.yshan.push.assets.fetch.api;

import com.yshan.push.assets.entity.ContentSource;
import com.yshan.push.assets.fetch.ContentProviderSerivce;
import com.yshan.push.assets.fetch.FetchSnapshot;
import com.yshan.push.enums.ProviderTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 拉取Apify actor的数据
 *
 */
@Slf4j
@Component
public class ApifyContentProvider extends ContentProviderSerivce {

    @Override
    public ProviderTypeEnum providerType() {
        return ProviderTypeEnum.PROVIDER_APIFY;
    }

    @Override
    public FetchSnapshot fetch(ContentSource source) {
        return null;
    }
}
