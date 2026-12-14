package com.yshan.push.assets.fetch.api;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yshan.push.assets.entity.ContentSource;
import com.yshan.push.enums.ContentTypeEnum;
import com.yshan.push.enums.ProviderTypeEnum;
import com.yshan.push.assets.fetch.ContentProviderSerivce;
import com.yshan.push.assets.fetch.FetchSnapshot;
import com.yshan.push.assets.fetch.FetchedItem;
import com.yshan.push.http.RemoteHttpGateway;
import com.yshan.push.http.SourceHttpProxy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Hacker News Algolia 检索。固定使用 /search_by_date，按发布时间倒序，只取最近 30 天。
 * source_config 示例：
 * {"query":"side hustle OR passive income OR freelance","min_points":40,"tags":"story","limit":15}
 * 未配置 min_points 时默认 50，用来丢掉低热度帖。
 */
@Slf4j
@Component
public class HackerNewsAlgoliaContentProvider extends ContentProviderSerivce {

    private static final String SEARCH_BY_DATE_URL = "https://hn.algolia.com/api/v1/search_by_date";
    private static final String DISCUSSION_URL = "https://news.ycombinator.com/item?id=%s";
    private static final String USER_AGENT = "automatic-push-hn-algolia/1.0";
    private static final int DEFAULT_MIN_POINTS = 50;
    private static final int DEFAULT_LIMIT = 15;
    private static final int MAX_LIMIT = 50;
    private static final int RECENT_DAYS = 30;
    private static final int TIMEOUT_MS = 20_000;

    @Autowired
    private RemoteHttpGateway remoteHttpGateway;

    @Override
    public ProviderTypeEnum providerType() {
        return ProviderTypeEnum.PROVIDER_HN_ALGOLIA;
    }

    @Override
    public FetchSnapshot fetch(ContentSource source) {
        JSONObject config = readConfig(source);
        String query = stringValue(config, "query", "");
        int minPoints = intValue(config, "min_points", DEFAULT_MIN_POINTS);
        if (minPoints < 0) {
            minPoints = 0;
        }
        String tags = stringValue(config, "tags", "story");
        int limit = intValue(config, "limit", DEFAULT_LIMIT);
        if (limit < 1) {
            limit = 1;
        }
        limit = Math.min(limit, MAX_LIMIT);
        long since = System.currentTimeMillis() / 1000L - RECENT_DAYS * 24L * 60L * 60L;
        String numericFilters = "points>=" + minPoints + ",created_at_i>" + since;

        String raw;
        if (SourceHttpProxy.enabled(source.getIsProxy())) {
            String url = UriComponentsBuilder.fromHttpUrl(SEARCH_BY_DATE_URL)
                    .queryParam("query", query)
                    .queryParam("tags", tags)
                    .queryParam("hitsPerPage", limit)
                    .queryParam("numericFilters", numericFilters)
                    .build()
                    .encode()
                    .toUriString();
            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", USER_AGENT);
            headers.set("Accept", "application/json");
            raw = remoteHttpGateway.getText(url, headers, "Hacker News Algolia请求失败");
        } else {
            HttpResponse response = HttpRequest.get(SEARCH_BY_DATE_URL)
                    .timeout(TIMEOUT_MS)
                    .header("User-Agent", USER_AGENT)
                    .header("Accept", "application/json")
                    .form("query", query)
                    .form("tags", tags)
                    .form("hitsPerPage", limit)
                    .form("numericFilters", numericFilters)
                    .execute();
            if (!response.isOk()) {
                throw new IllegalStateException("Hacker News Algolia请求失败，HTTP " + response.getStatus());
            }
            raw = response.body();
        }
        JSONObject body = JSON.parseObject(raw);
        JSONArray hits = body == null ? null : body.getJSONArray("hits");
        if (hits == null || hits.isEmpty()) {
            log.info("Hacker News Algolia无结果，源id={}，query={}，minPoints={}", source.getId(), query, minPoints);
            return FetchSnapshot.ok(new ArrayList<FetchedItem>(), source.getFetchCursor(), ContentTypeEnum.HTML.name());
        }
        List<FetchedItem> entries = new ArrayList<FetchedItem>(hits.size());
        long newest = 0L;
        for (int i = 0; i < hits.size(); i++) {
            JSONObject hit = hits.getJSONObject(i);
            FetchedItem item = toItem(hit);
            if (item == null) {
                continue;
            }
            entries.add(item);
            Long createdAt = longValue(hit, "created_at_i");
            if (createdAt != null && createdAt > newest) {
                newest = createdAt;
            }
        }
        String cursor = newest > 0 ? String.valueOf(newest) : source.getFetchCursor();
        log.info("Hacker News Algolia拉取完成，源id={}，query={}，minPoints={}，有效{}条",
                source.getId(), query, minPoints, entries.size());
        return FetchSnapshot.ok(entries, cursor, ContentTypeEnum.RSS.name());
    }

    private FetchedItem toItem(JSONObject hit) {
        if (hit == null) {
            return null;
        }
        String objectId = trimToNull(hit.getString("objectID"));
        String title = trimToNull(hit.getString("title"));
        if (objectId == null || title == null) {
            return null;
        }
        String externalUrl = trimToNull(hit.getString("url"));
        String discussionUrl = String.format(DISCUSSION_URL, objectId);
        String text = hit.getString("story_text");
        Long createdAt = longValue(hit, "created_at_i");

        FetchedItem item = new FetchedItem();
        item.setGuid("hn:" + objectId);
        item.setLink(externalUrl != null ? externalUrl : discussionUrl);
        item.setTitle(title);
        item.setAuthor(trimToNull(hit.getString("author")));
        item.setLanguage("en");
        item.setTags(tags(title));
        item.setPublishedTime(createdAt == null ? null : new Date(createdAt * 1000L));
        item.setSummary(summary(intObject(hit, "points"), intObject(hit, "num_comments"), text));
        item.setContent(content(title, externalUrl, discussionUrl, text));
        return item;
    }

    private String stringValue(JSONObject config, String key, String defaultValue) {
        String value = trimToNull(config.getString(key));
        return value == null ? defaultValue : value;
    }

    private int intValue(JSONObject config, String key, int defaultValue) {
        Integer value = intObject(config, key);
        return value == null ? defaultValue : value;
    }

    private Integer intObject(JSONObject json, String key) {
        Long value = longValue(json, key);
        if (value == null) {
            return null;
        }
        return value.intValue();
    }

    private Long longValue(JSONObject json, String key) {
        Object value = json.get(key);
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        String text = value.toString().trim();
        if (text.isEmpty()) {
            return null;
        }
        try {
            return Long.valueOf(text);
        }
        catch (NumberFormatException ex) {
            return null;
        }
    }

    private String content(String title, String externalUrl, String discussionUrl, String text) {
        StringBuilder builder = new StringBuilder();
        builder.append(title);
        if (externalUrl != null) {
            builder.append("\n原文：").append(externalUrl);
        }
        builder.append("\n讨论：").append(discussionUrl);
        if (text != null && !text.trim().isEmpty()) {
            builder.append("\n").append(text.trim());
        }
        return builder.toString();
    }

    private String summary(Integer score, Integer comments, String text) {
        StringBuilder builder = new StringBuilder();
        if (score != null) {
            builder.append(score).append(" points");
        }
        if (comments != null) {
            if (builder.length() > 0) {
                builder.append(", ");
            }
            builder.append(comments).append(" comments");
        }
        String plain = plain(text);
        if (plain != null) {
            if (builder.length() > 0) {
                builder.append(" | ");
            }
            builder.append(plain);
        }
        return builder.length() == 0 ? null : builder.toString();
    }

    private String tags(String title) {
        String normalized = title.toLowerCase();
        if (normalized.startsWith("ask hn")) {
            return "ask,story";
        }
        if (normalized.startsWith("show hn")) {
            return "show,story";
        }
        return "story";
    }

    private String plain(String html) {
        if (html == null) {
            return null;
        }
        String text = html
                .replaceAll("(?is)<[^>]+>", " ")
                .replace("&nbsp;", " ")
                .replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .replace("&#39;", "'")
                .replace("&#x27;", "'");
        text = text.replaceAll("\\s+", " ").trim();
        return text.isEmpty() ? null : text;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
