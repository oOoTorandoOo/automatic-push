package com.yshan.push.assets.fetch.api.xchannel;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yshan.common.core.constant.SecurityConstants;
import com.yshan.common.core.util.R;
import com.yshan.external.dto.TokenDTO;
import com.yshan.external.dto.TwitterTrendDto;
import com.yshan.external.feign.RemoteTwitterService;
import com.yshan.external.param.TwitterSearchParam;
import com.yshan.external.param.TwitterTokenParam;
import com.yshan.external.param.TwitterTrendsParam;
import com.yshan.push.assets.entity.ContentSource;
import com.yshan.push.enums.XSearchChannelEnum;
import com.yshan.push.assets.fetch.FetchedItem;
import com.yshan.push.utils.ExternalDtoJson;
import com.yshan.push.utils.HtmlUtils;
import com.yshan.push.utils.PushUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class XOfficialChannel extends XChannelService {


    private static final String DEFAULT_QUERY = "(AI OR \"大模型\") lang:zh min_faves:50 -is:retweet";
    private static final int DEFAULT_WOEID = 1;
    private static final int DEFAULT_LIMIT = 10;
    private static final int MIN_LIMIT = 10;
    private static final int MAX_LIMIT = 20;
    private static final int TREND_COUNT = 10;
    private static final int TITLE_LENGTH = 80;
    private static final int TAG_LIMIT = 240;
    private static final int MAX_TAG_NAMES = 5;

    @Autowired
    private RemoteTwitterService remoteTwitterService;

    @Override
    public XSearchChannelEnum channelType() {
        return XSearchChannelEnum.OFFICIAL;
    }

    @Override
    public List<FetchedItem> searchRecent(ContentSource source) {

        JSONObject config = readConfig(source);
        int woeid = PushUtils.intValue(config, "woeid", DEFAULT_WOEID);
        if (woeid <= 0) {
            woeid = DEFAULT_WOEID;
        }
        String query = PushUtils.stringValue(config, "query", DEFAULT_QUERY);
        int limit = PushUtils.intValue(config, "limit", DEFAULT_LIMIT);
        if (limit < MIN_LIMIT) {
            limit = MIN_LIMIT;
        }
        limit = Math.min(limit, MAX_LIMIT);

        JSONObject account = source.getChannelAccount();
        String clientId = account == null ? null : PushUtils.trimToNull(account.getString("clientId"));
        String clientSecret = account == null ? null : PushUtils.trimToNull(account.getString("clientSecret"));
        if (clientId == null || clientSecret == null) {
            throw new IllegalStateException("无法获取用户x配置");
        }
        Integer userId = account.getInteger("userId");

        String accessToken = accessToken(clientId, userId);

        /**
         * x 热门话题排行
         */
        JSONObject body = searchTweets(clientId, accessToken, config, limit);

        List<FetchedItem> entries = toTweets(body, source.getSourceName());

        return entries;
    }

    private String accessToken(String clientId, Integer userId) {

        String accessToken = "";
        try {
            TwitterTokenParam twitterTokenDTO = new TwitterTokenParam();
            twitterTokenDTO.setIsProxy(true);
            twitterTokenDTO.setClientId(clientId);
            R result = remoteTwitterService.getAccessToken(twitterTokenDTO, SecurityConstants.FROM_IN);
            if(result.getCode() == 0 && result.getData() != null) {
                TokenDTO tokenDTO = ExternalDtoJson.convert(result.getData(), TokenDTO.class);
                accessToken = tokenDTO.getAccessToken();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            log.info("获取 X 平台用户{} 访问令牌异常：{}", userId, ex.getMessage());
        }
        return accessToken;
    }

    private List<TwitterTrendDto> loadTrends(String clientId, String accessToken, int woeid, Integer sourceId) {

        if(StringUtils.isBlank(accessToken)) {
            log.info("X 热门话题拉取失败，accessToken 缺失");
            return null;
        }
        try {
            TwitterTrendsParam twitterTrendsParam = new TwitterTrendsParam();
            twitterTrendsParam.setAccessToken(accessToken);
            twitterTrendsParam.setClientId(clientId);
            twitterTrendsParam.setMaxTrends(TREND_COUNT);
            twitterTrendsParam.setWoeid(woeid);
            twitterTrendsParam.setIsProxy(true);
            R result = remoteTwitterService.loadTrends(twitterTrendsParam, SecurityConstants.FROM_IN);
            if(result.getCode() != 0 || result.getData() == null) {
                return null;
            }
            List<TwitterTrendDto> trends = ExternalDtoJson.convert(result.getData(), List.class);
            return trends;
        } catch (Exception ex) {
            log.warn("X 热门话题拉取失败，继续搜索，源id={}，woeid={}，{}", sourceId, woeid, PushUtils.safeText(ex.getMessage()));
            return new ArrayList<>();
        }
    }

    private JSONObject searchTweets(String clientId, String accessToken, JSONObject query, int limit) {

        if(StringUtils.isBlank(accessToken)) {
            log.info("X 最近帖搜索失败，accessToken 缺失");
            return null;
        }
        try {

            /**
             * • 语言过滤。lang:zh（中文）、lang:en（英文）、lang:ja（日文）等（注意：lang: 不能单独使用，必须配合关键词或账号等条件）。
             * • 组合逻辑。空格代表 AND，OR 代表或（需大写），- 代表排除，括号 () 用于分组。
             * • 常见操作符。from:用户名（指定作者）、#话题、has:images（包含图片）、-is:retweet（排除转推）、-is:reply（排除回复）。
             * query 组合示例：
             * ("AI" OR "人工智能") lang:zh -is:retweet （搜索过去 7 天内包含 AI 或人工智能、语言为中文且非转推的帖子）
             *
             * {"woeid":23424977,"query":"AI lang:zh -is:retweet","postFields":"created_at,lang,public_metrics,author_id,entities","maxResults":10,"sortOrder":"relevancy","limit":10}
             */
            TwitterSearchParam searchParam = ExternalDtoJson.convert(query, TwitterSearchParam.class);
            searchParam.setAccessToken(accessToken);
            searchParam.setClientId(clientId);
            log.info("调用X官方搜索推文接口，请求参数：{}", JSONObject.toJSONString(searchParam));
            R result = remoteTwitterService.searchRecent(searchParam, SecurityConstants.FROM_IN);
//            log.info("调用X官方搜索推文接口，响应结果：{}", JSONObject.toJSONString(result));
            if(result.getCode() != 0 || result.getData() == null) {
                return null;
            }
            JSONObject jsonObject = JSONObject.parseObject(JSONObject.toJSONString(result.getData()));

            log.info("X 最近帖搜索完成，jsonObject: {}", jsonObject.toJSONString());
            return jsonObject;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

    }

    private List<FetchedItem> toTweets(JSONObject body, String tags) {
        JSONArray data = body == null ? null : body.getJSONArray("data");
        if (data == null || data.isEmpty()) {
            return new ArrayList<FetchedItem>();
        }
        Map<String, JSONObject> users = users(body);
        List<FetchedItem> entries = new ArrayList<FetchedItem>(data.size());
        for (int i = 0; i < data.size(); i++) {
            FetchedItem item = toTweet(data.getJSONObject(i), users, tags);
            if (item != null) {
                entries.add(item);
            }
        }
        return entries;
    }

    private FetchedItem toTweet(JSONObject tweet, Map<String, JSONObject> users, String tags) {
        if (tweet == null) {
            return null;
        }
        String id = PushUtils.trimToNull(tweet.getString("id"));
        String text = PushUtils.trimToNull(tweet.getString("text"));
        if (id == null || text == null) {
            return null;
        }
        JSONObject user = users.get(PushUtils.trimToNull(tweet.getString("author_id")));
        String username = user == null ? null : PushUtils.trimToNull(user.getString("username"));
        String name = user == null ? null : PushUtils.trimToNull(user.getString("name"));

        FetchedItem item = new FetchedItem();
        item.setGuid("x:" + id);
        item.setLink(username == null
                ? "https://x.com/i/web/status/" + id
                : "https://x.com/" + username + "/status/" + id);
        item.setTitle(HtmlUtils.title(text));
        item.setSummary(summary(text, tweet.getJSONObject("public_metrics")));
        item.setContent(text);
        item.setAuthor(author(name, username));
        item.setLanguage(PushUtils.trimToNull(tweet.getString("lang")));
        item.setTags(tags);
        item.setPublishedTime(publishedTime(tweet.getString("created_at")));
        return item;
    }

    private Map<String, JSONObject> users(JSONObject body) {
        Map<String, JSONObject> users = new HashMap<String, JSONObject>();
        JSONObject includes = body.getJSONObject("includes");
        JSONArray rows = includes == null ? null : includes.getJSONArray("users");
        if (rows == null) {
            return users;
        }
        for (int i = 0; i < rows.size(); i++) {
            JSONObject user = rows.getJSONObject(i);
            if (user == null) {
                continue;
            }
            String id = PushUtils.trimToNull(user.getString("id"));
            if (id != null) {
                users.put(id, user);
            }
        }
        return users;
    }

    private List<FetchedItem> toTrendItems(List<TwitterTrendDto> trends, int woeid) {
        List<FetchedItem> entries = new ArrayList<FetchedItem>();
        if (trends == null) {
            return entries;
        }
        for (int i = 0; i < trends.size(); i++) {
            TwitterTrendDto trend = ExternalDtoJson.convert(trends.get(i), TwitterTrendDto.class);
            if (trend == null || trend.getName() == null) {
                continue;
            }
            String countText = trend.getTweetCount() == null ? "帖子数：不足1000" : "帖子数：" + trend.getTweetCount();
            FetchedItem item = new FetchedItem();
            item.setGuid("x:trend:" + woeid + ":" + trend.getName());
            item.setLink("https://x.com/search?q=" + PushUtils.encode(trend.getName()));
            item.setTitle(HtmlUtils.title(trend.getName()));
            item.setSummary(countText);
            item.setContent(trend.getName() + "\n" + countText);
            item.setTags(trendTags(trends));
            entries.add(item);
        }
        return entries;
    }

    private String trendTags(List<TwitterTrendDto> trends) {
        if (trends == null || trends.isEmpty()) {
            return null;
        }
        StringBuilder builder = new StringBuilder();
        int count = 0;

        for (int i = 0; i < trends.size() && count < MAX_TAG_NAMES; i++) {
            TwitterTrendDto trend = ExternalDtoJson.convert(trends.get(i), TwitterTrendDto.class);
//            TwitterTrendDto trend = trends.get(i);
            if (trend == null || trend.getName() == null) {
                continue;
            }
            String name = trend.getName().replace(',', ' ').trim();
            if (name.isEmpty()) {
                continue;
            }
            int extra = builder.length() == 0 ? name.length() : name.length() + 1;
            if (builder.length() + extra > TAG_LIMIT) {
                break;
            }
            if (builder.length() > 0) {
                builder.append(',');
            }
            builder.append(name);
            count++;
        }
        return builder.length() == 0 ? null : builder.toString();
    }


}
