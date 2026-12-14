package com.yshan.push.assets.fetch.api.xchannel;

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
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * GetXAPI 高级搜索。GET /twitter/tweet/advanced_search，每页最多约 20 条。
 * source_config 示例：{"query":"list:2127662432386695369 -filter:retweets within_time:4h","order":"latest","next_cursor":""}
 * order 为 latest 时 product=Latest，popular 时 product=Top。provider 填 GetXAPI。
 */
@Slf4j
@Component
public class GetXApiChannel extends XChannelService {

    private static final String SEARCH_URL = "https://api.getxapi.com/twitter/tweet/advanced_search";
    private static final int MAX_ATTEMPTS = 4;
    private static final int MAX_WAIT_SECONDS = 10;
    private static final Pattern RETRY_AFTER = Pattern.compile("\"retry_after\"\\s*:\\s*(\\d+)");

    @Value("${push.getxapi.api-key:}")
    private String apiKey;

    @Override
    public XSearchChannelEnum channelType() {
        return XSearchChannelEnum.GETXAPI;
    }

    /**
     * 按 X 搜索语法拉一页热帖。
     *
     * @param source 内容源
     * @return 帖文列表，没有结果时返回空列表
     */
    @Override
    public List<FetchedItem> searchRecent(ContentSource source) {
        requireApiKey(apiKey, "push.getxapi.api-key");
        boolean remote = SourceHttpProxy.enabled(source.getIsProxy());
        JSONObject config = readConfig(source);
        String query = requireQuery(config, "GetXAPI");
        String product = sortMode(config);
        StringBuilder url = new StringBuilder(SEARCH_URL);
        url.append("?q=").append(encodeQuery(query));
        url.append("&product=").append(encodeQuery(product));
        String cursor = PushUtils.trimToNull(config.getString("next_cursor"));
        if (cursor != null) {
            url.append("&cursor=").append(encodeQuery(cursor));
        }
        log.info("调用GetXAPI搜索推文，请求 url: {}", url.toString());
        ResponseEntity<String> response = exchangeGetWithRetry(headers(), url.toString(), remote);
        if (response.getStatusCode() != HttpStatus.OK && response.getStatusCode() != HttpStatus.CREATED) {
            throw new IllegalStateException("GetXAPI搜索失败，HTTP " + response.getStatusCodeValue());
        }
        JSONObject json = JSONObject.parseObject(response.getBody());
        if (json == null) {
            throw new IllegalStateException("GetXAPI搜索失败，响应不是JSON");
        }
        String error = PushUtils.firstNonBlank(json.getString("error"), json.getString("message"));
        if (error != null && json.getJSONArray("tweets") == null) {
            throw new IllegalStateException("GetXAPI搜索失败，" + PushUtils.safeText(error));
        }
        return toItems(json.getJSONArray("tweets"), query);
    }

    private List<FetchedItem> toItems(JSONArray data, String query) {
        List<FetchedItem> entries = new ArrayList<FetchedItem>();
        if (data == null || data.isEmpty()) {
            return entries;
        }
        for (int i = 0; i < data.size(); i++) {
            FetchedItem item = toTweet(data.getJSONObject(i), query);
            if (item != null) {
                entries.add(item);
            }
        }
        return entries;
    }

    private FetchedItem toTweet(JSONObject tweet, String query) {
        if (tweet == null) {
            return null;
        }
        JSONObject author = tweet.getJSONObject("author");
        String authorId = null;
        String username = null;
        String name = null;
        if (author != null) {
            authorId = author.getString("id");
            username = PushUtils.firstNonBlank(author.getString("userName"), author.getString("username"));
            name = author.getString("name");
            saveAuthor(authorId, username, name, author.getString("profilePicture"), author.getString("description"),
                    author.getInteger("favouritesCount"), author.getInteger("following"),
                    author.getInteger("followers"), author.getInteger("statusesCount"));
        }
        String fullText = PushUtils.firstNonBlank(tweet.getString("text"), tweet.getString("full_text"), tweet.getString("fullText"));
        return toFetchedItem(tweet.getString("id"), fullText, tweet.getString("lang"), username, name,
                mediaEntities(tweetMedia(tweet)), tweet.getInteger("likeCount"), tweet.getInteger("retweetCount"),
                tweet.getInteger("replyCount"), tweet.getString("createdAt"), query);
    }

    /**
     * GetXAPI 限流时返回 429 和 retry_after 秒数。按该秒数等待后重试，超过次数仍失败再抛出。
     *
     * @param headers 请求头
     * @param url 已编码的搜索地址
     * @param remote 是否走外网代理
     * @return 搜索响应
     */
    private ResponseEntity<String> exchangeGetWithRetry(HttpHeaders headers, String url, boolean remote) {
        RuntimeException last = null;
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                return exchangeGet(headers, url, remote);
            }
            catch (HttpStatusCodeException ex) {
                Integer waitSeconds = retryAfterSeconds(ex.getRawStatusCode(), ex.getResponseBodyAsString());
                if (waitSeconds == null || attempt == MAX_ATTEMPTS) {
                    throw ex;
                }
                log.info("GetXAPI限流，{}秒后重试，第{}次", waitSeconds, Integer.valueOf(attempt));
                sleep(waitSeconds.intValue());
                last = ex;
            }
            catch (IllegalStateException ex) {
                Integer waitSeconds = retryAfterSeconds(statusCode(ex.getMessage()), ex.getMessage());
                if (waitSeconds == null || attempt == MAX_ATTEMPTS) {
                    throw ex;
                }
                log.info("GetXAPI限流，{}秒后重试，第{}次", waitSeconds, Integer.valueOf(attempt));
                sleep(waitSeconds.intValue());
                last = ex;
            }
        }
        throw last;
    }

    private Integer retryAfterSeconds(int status, String body) {
        if (status != HttpStatus.TOO_MANY_REQUESTS.value()) {
            return null;
        }
        int seconds = 1;
        if (body != null) {
            Matcher matcher = RETRY_AFTER.matcher(body);
            if (matcher.find()) {
                seconds = Integer.parseInt(matcher.group(1));
            }
        }
        if (seconds < 1) {
            seconds = 1;
        }
        if (seconds > MAX_WAIT_SECONDS) {
            seconds = MAX_WAIT_SECONDS;
        }
        return Integer.valueOf(seconds);
    }

    private int statusCode(String message) {
        if (message == null) {
            return 0;
        }
        int index = message.indexOf("HTTP ");
        if (index < 0 || index + 8 > message.length()) {
            return 0;
        }
        String code = message.substring(index + 5, index + 8);
        try {
            return Integer.parseInt(code);
        }
        catch (NumberFormatException ex) {
            return 0;
        }
    }

    private void sleep(int seconds) {
        try {
            Thread.sleep(seconds * 1000L);
        }
        catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("GetXAPI搜索被中断", ex);
        }
    }

    private HttpHeaders headers() {
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey);
        return headers;
    }
}
