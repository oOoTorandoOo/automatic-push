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
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * TwexAPI 高级搜索。POST /twitter/advanced_search/page，每页最多 20 条。
 * source_config 示例：{"query":"lang:zh min_faves:300 -filter:retweets","order":"latest"}
 * order 取 latest 或 popular。provider 填 Twexapi，或在 X 源的 source_config.channel 填 Twexapi。
 */
@Slf4j
@Component
public class TwexapiChannel extends XChannelService {

    private static final String SEARCH_URL = "https://api.twexapi.io/twitter/advanced_search/page";

    @Value("${push.twexapi.api-key:}")
    private String apiKey;

    @Override
    public XSearchChannelEnum channelType() {
        return XSearchChannelEnum.TWEXAPI;
    }

    /**
     * 按 X 搜索语法拉一页热帖。
     *
     * @param source 内容源
     * @return 帖文列表，没有结果时返回空列表
     */
    @Override
    public List<FetchedItem> searchRecent(ContentSource source) {
        requireApiKey(apiKey, "push.twexapi.api-key");
        boolean remote = SourceHttpProxy.enabled(source.getIsProxy());
        JSONObject config = readConfig(source);
        String query = requireQuery(config, "TwexAPI");
        JSONObject body = new JSONObject();
        JSONArray terms = new JSONArray();
        terms.add(query);
        body.put("searchTerms", terms);
        body.put("sortBy", sortMode(config));
        String cursor = PushUtils.trimToNull(config.getString("next_cursor"));
        if (cursor != null) {
            body.put("next_cursor", cursor);
        }
        log.info("调用Twexapi搜索推文接口，请求参数：{}", body.toJSONString());
        ResponseEntity<String> response = exchangePost(headers(), SEARCH_URL, body, remote);
//        log.info("调用Twexapi搜索推文接口，响应结果：{}", JSONObject.toJSONString(response));
        if (response.getStatusCode() != HttpStatus.OK && response.getStatusCode() != HttpStatus.CREATED) {
            throw new IllegalStateException("TwexAPI搜索失败，HTTP " + response.getStatusCodeValue());
        }
        JSONObject json = JSONObject.parseObject(response.getBody());
        if (json == null) {
            throw new IllegalStateException("TwexAPI搜索失败，响应不是JSON");
        }
        Integer code = json.getInteger("code");
        if (code != null && code.intValue() != HttpStatus.OK.value()) {
            throw new IllegalStateException("TwexAPI搜索失败，" + PushUtils.safeText(json.getString("msg")));
        }
        JSONArray data = json.getJSONArray("data");
        return toItems(data, query);
    }

    private List<FetchedItem> toItems(JSONArray data, String query) {
        List<FetchedItem> entries = new ArrayList<FetchedItem>();
        if (data == null || data.isEmpty()) {
            return entries;
        }
        for (int i = 0; i < data.size(); i++) {
            JSONObject tweet = data.getJSONObject(i);
            FetchedItem item = toTweet(tweet, query);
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
        String id = PushUtils.firstNonBlank(tweet.getString("id"), tweet.getString("tweet_id"));
        String fullText = PushUtils.firstNonBlank(tweet.getString("full_text"), tweet.getString("text"));
        JSONObject user = tweet.getJSONObject("user");
        String authorId = user.getString("id");
        String username = user == null ? null : PushUtils.firstNonBlank(user.getString("screen_name"), user.getString("username"));
        String name = user == null ? null : PushUtils.firstNonBlank(user.getString("name"), user.getString("display_name"));
        if (user != null) {
            saveAuthor(authorId, username, name, user.getString("profile_image_url"), user.getString("description"),
                    user.getInteger("favourites_count"), user.getInteger("following_count"),
                    user.getInteger("followers_count"), user.getInteger("statuses_count"));
        }
        return toFetchedItem(id, fullText, tweet.getString("lang"), username, name, mediaEntities(tweetMedia(tweet)),
                tweet.getInteger("favorite_count"), tweet.getInteger("retweet_count"), tweet.getInteger("reply_count"),
                PushUtils.firstNonBlank(tweet.getString("created_at"), tweet.getString("created_at_datetime")), query);
    }

    private HttpHeaders headers() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey);
        return headers;
    }
}
