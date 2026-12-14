package com.yshan.push.assets.fetch.api.xchannel;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yshan.push.assets.entity.ContentSource;
import com.yshan.push.enums.XSearchChannelEnum;
import com.yshan.push.assets.fetch.FetchedItem;
import com.yshan.push.http.SourceHttpProxy;
import com.yshan.push.utils.PushUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Apify 同步拉取 X 帖文。
 * 宽搜索默认 apidojo~tweet-scraper，它要求单次至少 50 条，少于 50 条会返回空数组。
 * list: 和时间窗口这类小结果改走 apidojo~twitter-scraper-lite。
 * source_config 示例：{"query":"list:2127662432386695369 -filter:retweets -filter:replies within_time:4h","order":"latest","limit":20}
 */
@Slf4j
@Component
public class ApifyChannel extends XChannelService {

    private static final String RUN_URL = "https://api.apify.com/v2/acts/%s/run-sync-get-dataset-items?timeout=180";
    /** 大批量搜索。单次不足 50 条时数据集是空的。 */
    private static final String BULK_ACTOR = "apidojo~tweet-scraper";
    /** 没有 50 条下限，适合 List 和 within_time 这种小结果。 */
//    private static final String FLEX_ACTOR = "apidojo~twitter-scraper-lite";
    private static final String FLEX_ACTOR = "xquik~x-tweet-scraper";
    private static final int BULK_MIN_ITEMS = 50;
    private static final int DEFAULT_LIMIT = 20;
    private static final int MAX_LIMIT = 50;
    private static final Pattern LIST_ID = Pattern.compile("(?:^|\\s)list:(\\d+)");
    private static final Pattern WITHIN_TIME = Pattern.compile("within_time:(\\d+)([smhd])", Pattern.CASE_INSENSITIVE);

    @Value("${push.apify.api-key:}")
    private String token;

    @Override
    public XSearchChannelEnum channelType() {
        return XSearchChannelEnum.APIFY;
    }

    /**
     * 按 X 搜索语法同步跑一页热帖。
     *
     * @param source 内容源
     * @return 帖文列表，没有结果时返回空列表
     */
    @Override
    public List<FetchedItem> searchRecent(ContentSource source) {
        requireApiKey(token, "push.apify.api-key");
        boolean remote = SourceHttpProxy.enabled(source.getIsProxy());
        JSONObject config = readConfig(source);
        String query = requireQuery(config, "Apify");
        int limit = PushUtils.intValue(config, "limit", DEFAULT_LIMIT);
        if (limit < 1) {
            limit = MAX_LIMIT;
        }
        if (limit > MAX_LIMIT) {
            limit = MAX_LIMIT;
        }
        String actor = actorId(config, query, limit);
        JSONObject body = requestBody(query, actor, limit, config);
        String url = String.format(RUN_URL, actor);
        log.info("调用Apify搜索推文，请求参数：{}", actor, body.getInteger("maxItems"), query);
        ResponseEntity<String> response = exchangePost(headers(), url, body, remote);
        if (response.getStatusCode() != HttpStatus.OK && response.getStatusCode() != HttpStatus.CREATED) {
            throw new IllegalStateException("Apify搜索失败，HTTP " + response.getStatusCodeValue());
        }
        JSONArray items = parseItems(response.getBody());
        log.info("Apify搜索返回{}条，源id={}", Integer.valueOf(items.size()), source.getId());
        return toItems(items, query, limit);
    }

    /**
     * 未指定 actor 时，List 或条数不足 50 的查询走 lite，避免 tweet-scraper 返回空数组。
     *
     * @param config 内容源配置
     * @param query 搜索语句
     * @param limit 期望条数
     * @return Actor 标识
     */
    private String actorId(JSONObject config, String query, int limit) {
        String configured = PushUtils.trimToNull(config.getString("actor"));
        if (configured != null) {
            String actor = configured.replace("/", "~").trim();
            if (actor.length() > 0) {
                return actor;
            }
        }
        if (listId(query) != null || limit < BULK_MIN_ITEMS) {
            return FLEX_ACTOR;
        }
        return BULK_ACTOR;
    }

    private JSONObject requestBody(String query, String actor, int limit, JSONObject config) {
        JSONObject body = new JSONObject();
        JSONArray terms = new JSONArray();
        terms.add(query);
        /**
         * xquik/x-tweet-scraper 接口请求参数：
         *
         * listIds": [
         *     "1748648376080666720"
         *   ],
         */
        List<String> listIds = new ArrayList<>();
        if(config.containsKey("list")) {
            String listStr = config.getString("list");
            listIds = Arrays.asList(listStr);
            body.put("listIds", listIds);
        }

        if(config.containsKey("searchTerms")) {
            body.put("searchTerms", config.getString("searchTerms"));
        }
//        if(config.containsKey("order")) {
//            body.put("queryType", config.getString("order"));
//        } else {
//            body.put("queryType", "Latest + Top");
//        }
        body.put("queryType", "Latest + Top");
        //min_faves:50 -filter:retweets -filter:replies within_time:4h
        body.put("min_faves", 300);
        body.put("-filter:nativeretweets", true);
        body.put("-filter:replies", true);
        body.put("lang", "zh");

//        body.put("sort", sortMode(config));
        int maxItems = limit;
        if (BULK_ACTOR.equals(actor) && maxItems < BULK_MIN_ITEMS) {
            maxItems = BULK_MIN_ITEMS;
        }
        body.put("maxItems", Integer.valueOf(maxItems));
        return body;
    }

    private String listId(String query) {
        Matcher matcher = LIST_ID.matcher(query);
        if (!matcher.find()) {
            return null;
        }
        return matcher.group(1);
    }

    private JSONArray parseItems(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalStateException("Apify搜索失败，响应为空");
        }
        String text = raw.trim();
        if (text.startsWith("[")) {
            JSONArray items = JSON.parseArray(text);
            if (items == null) {
                throw new IllegalStateException("Apify搜索失败，响应不是JSON数组");
            }
            return items;
        }
        JSONObject json = JSON.parseObject(text);
        if (json == null) {
            throw new IllegalStateException("Apify搜索失败，响应不是JSON");
        }
        String message = PushUtils.firstNonBlank(json.getString("error"), json.getString("message"));
        if (message != null) {
            throw new IllegalStateException("Apify搜索失败，" + PushUtils.safeText(message));
        }
        JSONArray items = json.getJSONArray("items");
        if (items == null) {
            items = json.getJSONArray("data");
        }
        return items == null ? new JSONArray() : items;
    }

    private List<FetchedItem> toItems(JSONArray data, String query, int limit) {
        List<FetchedItem> entries = new ArrayList<FetchedItem>();
        if (data == null || data.isEmpty()) {
            return entries;
        }
        boolean skipRetweet = query.contains("-filter:retweets") || query.contains("-is:retweet");
        boolean skipReply = query.contains("-filter:replies") || query.contains("-is:reply");
        Long withinMillis = withinMillis(query);
        long now = System.currentTimeMillis();
        Map<String, FetchedItem> unique = new LinkedHashMap<String, FetchedItem>();
        for (int i = 0; i < data.size(); i++) {
            JSONObject tweet = data.getJSONObject(i);
            if (!accept(tweet, skipRetweet, skipReply, withinMillis, now)) {
                continue;
            }
            FetchedItem item = toTweet(tweet, query);
            if (item != null && item.getGuid() != null && !unique.containsKey(item.getGuid())) {
                unique.put(item.getGuid(), item);
            }
            if (unique.size() >= limit) {
                break;
            }
        }
        entries.addAll(unique.values());
        return entries;
    }

    private boolean accept(JSONObject tweet, boolean skipRetweet, boolean skipReply, Long withinMillis, long now) {
        if (tweet == null) {
            return false;
        }
        if (skipRetweet && Boolean.TRUE.equals(tweet.getBoolean("isRetweet"))) {
            return false;
        }
        if (skipReply && Boolean.TRUE.equals(tweet.getBoolean("isReply"))) {
            return false;
        }
        if (withinMillis == null) {
            return true;
        }
        String createdAt = PushUtils.firstNonBlank(tweet.getString("createdAt"), tweet.getString("created_at"));
        Date published = publishedTime(createdAt);
        if (published == null) {
            return true;
        }
        return now - published.getTime() <= withinMillis.longValue();
    }

    private Long withinMillis(String query) {
        Matcher matcher = WITHIN_TIME.matcher(query);
        if (!matcher.find()) {
            return null;
        }
        long amount = Long.parseLong(matcher.group(1));
        char unit = Character.toLowerCase(matcher.group(2).charAt(0));
        long factor = 1000L;
        if (unit == 'm') {
            factor = 60L * 1000L;
        }
        else if (unit == 'h') {
            factor = 60L * 60L * 1000L;
        }
        else if (unit == 'd') {
            factor = 24L * 60L * 60L * 1000L;
        }
        return Long.valueOf(amount * factor);
    }

    private FetchedItem toTweet(JSONObject tweet, String query) {
        if (tweet == null) {
            return null;
        }
        JSONObject author = tweet.getJSONObject("author");
        String authorId = author.getString("id");
        String username = author == null ? null : PushUtils.firstNonBlank(author.getString("userName"), author.getString("username"));
        String name = author == null ? null : author.getString("name");
        if (author != null) {
            saveAuthor(authorId, username, name, author.getString("profilePicture"), author.getString("description"),
                    author.getInteger("favouritesCount"), author.getInteger("following"),
                    author.getInteger("followers"), author.getInteger("statusesCount"));
        }
        String fullText = PushUtils.firstNonBlank(tweet.getString("fullText"), tweet.getString("text"), tweet.getString("full_text"));
        String createdAt = PushUtils.firstNonBlank(tweet.getString("createdAt"), tweet.getString("created_at"));
        return toFetchedItem(tweet.getString("id"), fullText, tweet.getString("lang"), username, name,
                mediaEntities(tweetMedia(tweet)), tweet.getInteger("likeCount"), tweet.getInteger("retweetCount"),
                tweet.getInteger("replyCount"), createdAt, query);
    }

    private HttpHeaders headers() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        return headers;
    }
}
