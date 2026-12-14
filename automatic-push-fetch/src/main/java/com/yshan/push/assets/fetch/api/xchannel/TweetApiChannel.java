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
 * TweetAPI 搜索。GET https://api.tweetapi.com/tw-v2/search。
 * source_config 示例：{"query":"lang:zh min_faves:300 -filter:retweets","order":"latest","next_cursor":""}
 * type 由 order 决定，latest 对应 Latest，popular 对应 Top。provider 填 TweetAPI。
 */
@Slf4j
@Component
public class TweetApiChannel extends XChannelService {

    private static final String SEARCH_URL = "https://api.tweetapi.com/tw-v2/search";

    @Value("${push.tweetapi.api-key:}")
    private String apiKey;

    @Override
    public XSearchChannelEnum channelType() {
        return XSearchChannelEnum.TWEETAPI;
    }

    /**
     * 按 X 搜索语法拉一页热帖。
     *
     * @param source 内容源
     * @return 帖文列表，没有结果时返回空列表
     */
    @Override
    public List<FetchedItem> searchRecent(ContentSource source) {
        requireApiKey(apiKey, "push.tweetapi.api-key");
        boolean remote = SourceHttpProxy.enabled(source.getIsProxy());
        JSONObject config = readConfig(source);
        String query = requireQuery(config, "TweetAPI");
        String type = sortMode(config);
        StringBuilder url = new StringBuilder(SEARCH_URL);
        url.append("?query=").append(encodeQuery(query));
        url.append("&type=").append(encodeQuery(type));
        String cursor = PushUtils.trimToNull(config.getString("next_cursor"));
        if (cursor != null) {
            url.append("&cursor=").append(encodeQuery(cursor));
        }
        log.info("调用TweetAPI搜索推文，请求url:{}", url);
        ResponseEntity<String> response = exchangeGet(headers(), url.toString(), remote);
//        log.info("调用TweetAPI搜索推文，响应结果：{}", JSONObject.toJSONString(response));
        if (response.getStatusCode() != HttpStatus.OK && response.getStatusCode() != HttpStatus.CREATED) {
            throw new IllegalStateException("TweetAPI搜索失败，HTTP " + response.getStatusCodeValue());
        }
        JSONObject json = JSONObject.parseObject(response.getBody());
        if (json == null) {
            throw new IllegalStateException("TweetAPI搜索失败，响应不是JSON");
        }
        return toItems(json.getJSONArray("data"), query);
    }

    private List<FetchedItem> toItems(JSONArray data, String query) {
        List<FetchedItem> entries = new ArrayList<FetchedItem>();
        if (data == null || data.isEmpty()) {
            return entries;
        }
        for (int i = 0; i < data.size(); i++) {
            JSONObject row = data.getJSONObject(i);
            JSONObject tweet = unwrap(row);
            FetchedItem item = toTweet(tweet, query);
            if (item != null) {
                entries.add(item);
            }
        }
        return entries;
    }

    private JSONObject unwrap(JSONObject row) {
        if (row == null) {
            return null;
        }
        JSONObject content = row.getJSONObject("content");
        if (content != null && PushUtils.trimToNull(content.getString("id")) != null) {
            return content;
        }
        return row;
    }

    private FetchedItem toTweet(JSONObject tweet, String query) {
        if (tweet == null) {
            return null;
        }
        JSONObject note = tweet.getJSONObject("noteTweet");
        String noteText = note == null ? null : note.getString("text");
        String fullText = PushUtils.firstNonBlank(noteText, tweet.getString("text"), tweet.getString("fullText"));
        JSONObject author = tweet.getJSONObject("author");
        String authorId = author.getString("id");
        String username = author == null ? null : PushUtils.firstNonBlank(author.getString("username"), author.getString("userName"));
        String name = author == null ? null : author.getString("name");
        if (author != null) {
            saveAuthor(authorId, username, name,
                    PushUtils.firstNonBlank(author.getString("profilePicture"), author.getString("profileImageUrl")),
                    PushUtils.firstNonBlank(author.getString("bio"), author.getString("description")),
                    author.getInteger("favouritesCount"), author.getInteger("followingCount"),
                    author.getInteger("followersCount"), author.getInteger("statusesCount"));
        }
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
