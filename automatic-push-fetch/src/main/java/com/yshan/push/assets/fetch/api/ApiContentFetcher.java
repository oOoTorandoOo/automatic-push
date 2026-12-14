package com.yshan.push.assets.fetch.api;

import com.yshan.push.assets.entity.ContentSource;
import com.yshan.push.enums.SourceTypeEnum;
import com.yshan.push.assets.router.ContentProviderRouter;
import com.yshan.push.assets.fetch.ContentFetcherSerivce;
import com.yshan.push.assets.fetch.FetchSnapshot;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 官方 API 拉取。按内容源上的 provider 再定位到具体提供方。
 */
@Component
public class ApiContentFetcher implements ContentFetcherSerivce {

    @Autowired
    private ContentProviderRouter contentProviderFactory;

    @Override
    public SourceTypeEnum sourceType() {
        return SourceTypeEnum.SOURCE_API;
    }

    @Override
    public FetchSnapshot fetch(ContentSource source) {
        if (source.getProvider() == null || source.getProvider().trim().isEmpty()) {
            throw new IllegalStateException("官方API内容源缺少provider");
        }
        return contentProviderFactory.get(source.getProvider().trim()).fetch(source);
    }
}
