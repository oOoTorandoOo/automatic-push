package com.yshan.push.assets.router;

import com.yshan.push.assets.fetch.ContentFetcherSerivce;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class ContentFetcherRouter {
    private final Map<Integer, ContentFetcherSerivce> fetchers;

    public ContentFetcherRouter(List<ContentFetcherSerivce> fetchers) {
        this.fetchers = fetchers.stream()
                .collect(Collectors.toMap(f -> f.sourceType().getCode(), Function.identity()));
    }

    public ContentFetcherSerivce get(Integer sourceType) {
        ContentFetcherSerivce fetcher = fetchers.get(sourceType);
        if (fetcher == null) {
            throw new IllegalStateException("未支持的内容源类型：" + sourceType);
        }
        return fetcher;
    }
}