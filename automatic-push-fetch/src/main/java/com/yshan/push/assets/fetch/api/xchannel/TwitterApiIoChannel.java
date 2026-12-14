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

import java.util.ArrayList;
import java.util.List;

/**
 * TwitterAPI.io 高级搜索。GET /twitter/tweet/advanced_search，每页最多 20 条。
 * source_config 示例：{"query":"lang:zh min_faves:300 -filter:retweets","order":"latest","next_cursor":""}
 * order 为 latest 时 queryType=Latest，popular 时 queryType=Top。provider 填 TwitterAPI。
 */
@Slf4j
@Component
public class TwitterApiIoChannel extends XChannelService {

    private static final String SEARCH_URL = "https://api.twitterapi.io/twitter/tweet/advanced_search";

    @Value("${push.twitterapi.api-key:}")
    private String apiKey;

    @Override
    public XSearchChannelEnum channelType() {
        return XSearchChannelEnum.TWITTERAPI;
    }

    /**
     * 按 X 搜索语法拉一页热帖。
     *
     * @param source 内容源
     * @return 帖文列表，没有结果时返回空列表
     */
    @Override
    public List<FetchedItem> searchRecent(ContentSource source) {
        requireApiKey(apiKey, "push.twitterapi.api-key");
        boolean remote = SourceHttpProxy.enabled(source.getIsProxy());
        JSONObject config = readConfig(source);
        String query = requireQuery(config, "TwitterAPI.io");
        String queryType = sortMode(config);
        StringBuilder url = new StringBuilder(SEARCH_URL);
        url.append("?query=").append(encodeQuery(query));
        url.append("&queryType=").append(encodeQuery(queryType));
        String cursor = PushUtils.trimToNull(config.getString("next_cursor"));
        if (cursor != null) {
            url.append("&cursor=").append(encodeQuery(cursor));
        }
        log.info("调用TwitterAPI.io搜索推文接口，请求 URL: {}", url.toString());
        ResponseEntity<String> response = exchangeGet(headers(), url.toString(), remote);
//        log.info("调用TwitterAPI.io搜索推文接口，响应结果：{}", JSONObject.toJSONString(response));

        if (response.getStatusCode() != HttpStatus.OK && response.getStatusCode() != HttpStatus.CREATED) {
            throw new IllegalStateException("TwitterAPI.io搜索失败，HTTP " + response.getStatusCodeValue());
        }
        JSONObject json = JSONObject.parseObject(response.getBody());
        if (json == null) {
            throw new IllegalStateException("TwitterAPI.io搜索失败，响应不是JSON");
        }
        if (PushUtils.trimToNull(json.getString("message")) != null && json.getJSONArray("tweets") == null) {
            throw new IllegalStateException("TwitterAPI.io搜索失败，" + PushUtils.safeText(json.getString("message")));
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
        String authorId = author.getString("id");
        String username = author == null ? null : PushUtils.firstNonBlank(author.getString("userName"), author.getString("username"));
        String name = author == null ? null : author.getString("name");
        if (author != null) {
            saveAuthor(authorId, username, name, author.getString("profilePicture"), author.getString("description"),
                    author.getInteger("favouritesCount"), author.getInteger("following"),
                    author.getInteger("followers"), author.getInteger("statusesCount"));
        }
        String fullText = PushUtils.firstNonBlank(tweet.getString("text"), tweet.getString("full_text"));
        return toFetchedItem(tweet.getString("id"), fullText, tweet.getString("lang"), username, name,
                mediaEntities(tweetMedia(tweet)), tweet.getInteger("likeCount"), tweet.getInteger("retweetCount"),
                tweet.getInteger("replyCount"), tweet.getString("createdAt"), query);
    }

    private HttpHeaders headers() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-API-Key", apiKey);
        return headers;
    }
}
