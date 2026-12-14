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

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Hacker News 官方 Firebase API。拉取 topstories.json 中的热门帖，再按 id 读取 item。
 * source_config 可选：{"limit":20}，默认 20，最大 50。
 * source_url 为空时使用官方热门列表地址。
 */
@Slf4j
@Component
public class HackerNewsContentProvider extends ContentProviderSerivce {

    private static final String TOP_STORIES_URL = "https://hacker-news.firebaseio.com/v0/topstories.json";
    private static final String ITEM_URL = "https://hacker-news.firebaseio.com/v0/item/%s.json";
    private static final String DISCUSSION_URL = "https://news.ycombinator.com/item?id=%s";
    private static final String USER_AGENT = "automatic-push-hn/1.0";
    private static final int DEFAULT_LIMIT = 20;
    private static final int MAX_LIMIT = 50;
    private static final int TIMEOUT_MS = 20_000;

    @Autowired
    private RemoteHttpGateway remoteHttpGateway;

    @Override
    public ProviderTypeEnum providerType() {
        return ProviderTypeEnum.PROVIDER_HN;
    }

    @Override
    public FetchSnapshot fetch(ContentSource source) {
        int limit = resolveLimit(source);
        boolean remote = SourceHttpProxy.enabled(source.getIsProxy());
        String listUrl = source.getSourceUrl() == null || source.getSourceUrl().trim().isEmpty()
                ? TOP_STORIES_URL : source.getSourceUrl().trim();
        JSONArray ids = JSON.parseArray(httpGet(listUrl, remote));
        if (ids == null || ids.isEmpty()) {
            return FetchSnapshot.ok(new ArrayList<FetchedItem>(), source.getFetchCursor(), ContentTypeEnum.HTML.name());
        }
        int size = Math.min(limit, ids.size());
        List<FetchedItem> entries = new ArrayList<FetchedItem>(size);
        long maxId = 0L;
        for (int i = 0; i < size; i++) {
            Long id = ids.getLong(i);
            if (id == null) {
                continue;
            }
            if (id > maxId) {
                maxId = id;
            }
            FetchedItem item = toItem(id, remote);
            if (item != null) {
                entries.add(item);
            }
        }
        String cursor = maxId > 0 ? String.valueOf(maxId) : source.getFetchCursor();
        log.info("Hacker News热门帖拉取完成，源id={}，请求{}条，有效{}条", source.getId(), size, entries.size());
        return FetchSnapshot.ok(entries, cursor, ContentTypeEnum.RSS.name());
    }

    private FetchedItem toItem(Long id, boolean remote) {
        String body = httpGet(String.format(ITEM_URL, id), remote);
        if (body == null || body.trim().isEmpty() || "null".equals(body.trim())) {
            return null;
        }
        JSONObject story = JSON.parseObject(body);
        if (story == null || story.getBooleanValue("deleted") || story.getBooleanValue("dead")) {
            return null;
        }
        String type = story.getString("type");
        if (type != null && !"story".equals(type)) {
            return null;
        }
        String title = trimToNull(story.getString("title"));
        if (title == null) {
            return null;
        }
        /**
         * score >= 50 或更高（热度）
         * descendants >= 20（有讨论价值）
         */
//        int score = story.getInteger("score") != null ? story.getInteger("score") : 0;
//        if(score < 50) {
//            return null;
//        }
//        int descendants = story.getInteger("descendants") != null ? story.getInteger("descendants") : 0;
//        if(descendants < 20) {
//            return null;
//        }

        String externalUrl = trimToNull(story.getString("url"));
        String discussionUrl = String.format(DISCUSSION_URL, id);
        String text = story.getString("text");
        Long time = story.getLong("time");

        FetchedItem item = new FetchedItem();
        item.setGuid("hn:" + id);
        item.setLink(externalUrl != null ? externalUrl : discussionUrl);
        item.setTitle(title);
        item.setAuthor(trimToNull(story.getString("by")));
        item.setLanguage("en");
        item.setTags(tags(title, type));
        item.setPublishedTime(time == null ? null : new Date(time * 1000L));
        item.setSummary(summary(story.getInteger("score"), story.getInteger("descendants"), text));
        item.setContent(content(title, externalUrl, discussionUrl, text));
        return item;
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

    private String tags(String title, String type) {
        String normalized = title.toLowerCase();
        if (normalized.startsWith("ask hn")) {
            return "ask,story";
        }
        if (normalized.startsWith("show hn")) {
            return "show,story";
        }
        return type == null ? "story" : type;
    }

    private int resolveLimit(ContentSource source) {
        int limit = DEFAULT_LIMIT;
        String config = source.getSourceConfig();
        if (config != null && !config.trim().isEmpty()) {
            JSONObject json = JSON.parseObject(config);
            if (json != null && json.getInteger("limit") != null) {
                limit = json.getInteger("limit");
            }
        }
        if (limit < 1) {
            return 1;
        }
        return Math.min(limit, MAX_LIMIT);
    }

    private String httpGet(String url, boolean remote) {
        if (remote) {
            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", USER_AGENT);
            headers.set("Accept", "application/json");
            return remoteHttpGateway.getText(url, headers, "Hacker News请求失败，url=" + url);
        }
        HttpResponse response = HttpRequest.get(url)
                .timeout(TIMEOUT_MS)
                .header("User-Agent", USER_AGENT)
                .header("Accept", "application/json")
                .execute();
        if (!response.isOk()) {
            throw new IllegalStateException("Hacker News请求失败，HTTP " + response.getStatus() + "，url=" + url);
        }
        return response.body();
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
