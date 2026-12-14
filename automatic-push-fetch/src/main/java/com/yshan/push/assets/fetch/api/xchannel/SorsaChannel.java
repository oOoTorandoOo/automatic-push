package com.yshan.push.assets.fetch.api.xchannel;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yshan.push.assets.entity.ContentAuthor;
import com.yshan.push.assets.entity.ContentSource;
import com.yshan.push.enums.XSearchChannelEnum;
import com.yshan.push.enums.ProviderTypeEnum;
import com.yshan.push.assets.fetch.FetchedItem;
import com.yshan.push.http.SourceHttpProxy;
import com.yshan.push.assets.service.ContentAuthorService;
import com.yshan.push.utils.ExternalDtoJson;
import com.yshan.push.utils.HtmlUtils;
import com.yshan.push.utils.PushUtils;
import com.yshan.push.assets.vo.MediaRefVO;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.web.client.HttpStatusCodeException;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Slf4j
@Component
public class SorsaChannel extends XChannelService {

    @Value("${push.sorsa.api-key}")
    private String apiKey;

    private static final String SEARCH_URL = "https://api.sorsa.io/v3/search-tweets";
    private static final int MAX_ATTEMPTS = 4;
    private static final int[] RETRY_WAIT_SECONDS = new int[] {2, 4, 8};
    private static final String TRENDS_URL = "https://api.sorsa.io/v3/trends/";
    private static final Pattern URL_PATTERN = Pattern.compile("https?://[^\\s<>\"']+");
    private static final int MIN_TEXT_LENGTH = 80;
    /** Sorsa 的 created_at 沿用 X 的 UTC 格式，不是 ISO-8601。 */
    private static final String SORSA_DATE_PATTERN = "EEE MMM dd HH:mm:ss Z yyyy";
    /**
     * AI热门搜索
     * {"isTrend":0,"woeid":23424977,"query":"(AI OR #AI OR OpenAI OR ChatGPT OR
     * Claude OR DeepSeek OR LLM OR \"Artificial Intelligence\") min_faves:300
     * min_replies:20 -filter:retweets -filter:replies (lang:en OR
     * lang:zh)","order":"popular"}
     *
     * 抓取全网英文区最新高赞爆款（不限任何领域）：
     * {"isTrend":0,"woeid":1,"query":"filter:blue_verified min_faves:2000
     * min_replies:100 -filter:retweets -filter:replies within_time:4h
     * lang:en","order":"latest"}
     *
     * 抓取全网中文区最新高赞爆款（不限任何领域）：
     * {"isTrend":0,"woeid":1,"query":"lang:zh min_faves:300 min_replies:100
     * -filter:retweets -filter:replies within_time:4h","order":"latest"}
     *
     *
     * 极简全网“纯爆款雷达”（不分语言）
     * -zzzzqqqq9999 min_faves:5000 min_replies:200 -filter:retweets -filter:replies
     * within_time:4h
     */
    private static final String DEFAULT_QUERY = "(AI OR #AI OR OpenAI OR ChatGPT OR Claude OR DeepSeek OR LLM OR \"Artificial Intelligence\") min_faves:300 min_replies:20 -filter:retweets -filter:replies (lang:en OR lang:zh)";

    @Autowired
    private ContentAuthorService contentAuthorService;

    @Override
    public XSearchChannelEnum channelType() {
        return XSearchChannelEnum.SORSA;
    }

    /**
     * 调用 Sorsa POST /v3/search-tweets。query 使用 X 搜索语法，order 只接受 popular 或 latest。
     */
    @Override
    public List<FetchedItem> searchRecent(ContentSource source) {

        if (PushUtils.trimToNull(apiKey) == null) {
            throw new IllegalStateException("Sorsa搜索失败，未配置push.sorsa.api-key");
        }

        boolean remote = SourceHttpProxy.enabled(source.getIsProxy());
        List<FetchedItem> entries = null;
        try {
            JSONObject config = readConfig(source);
            String nextCursor = PushUtils.trimToNull(config.getString("next_cursor"));
            String query = PushUtils.stringValue(config, "query", DEFAULT_QUERY);
            if (PushUtils.trimToNull(query) == null) {
                throw new IllegalStateException("Sorsa搜索失败，query参数缺失");
            }
            String order = PushUtils.stringValue(config, "order", "popular");
            if ("lates".equalsIgnoreCase(order) || "latest".equalsIgnoreCase(order)) {
                order = "latest";
            }
            else {
                order = "popular";
            }

            JSONObject json = new JSONObject();
            json.put("query", query);
            json.put("order", order);
            if (nextCursor != null) {
                json.put("next_cursor", nextCursor);
            }
            log.info("调用Sorsa搜索推文接口，接口请求参数：{}", json.toJSONString());
            ResponseEntity<String> response = exchangePostWithRetry(getHeaders(), SEARCH_URL, json, remote);
//            log.info("调用Sorsa搜索推文接口，响应结果：{}", JSONObject.toJSONString(response));

            if (response.getStatusCode() != HttpStatus.OK && response.getStatusCode() != HttpStatus.CREATED) {
                throw new IllegalStateException("Sorsa搜索失败，HTTP " + response.getStatusCodeValue());
            }
            JSONObject jsonObject = JSONObject.parseObject(response.getBody());
            if (jsonObject == null) {
                throw new IllegalStateException("Sorsa搜索失败，响应不是JSON");
            }

            JSONArray data = jsonObject == null ? null : jsonObject.getJSONArray("tweets");
            if (data == null || data.isEmpty()) {
                return null;
            }

            entries = new ArrayList<>();
            for (int i = 0; i < data.size(); i++) {
                log.info("-----帖子接口内容:{}-{}", i, data.getJSONObject(i).toJSONString());
                FetchedItem item = toTweet(data.getJSONObject(i), query);
                if (item != null) {
                    entries.add(item);
                }
            }

        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Sorsa搜索失败：" + PushUtils.safeText(e.getMessage()), e);
        }

        return entries;

    }

    /**
     * Sorsa 返回 502、503 或 429 时表示这次搜索暂时不可用。按 2 秒、4 秒、8 秒等待后重试。
     *
     * @param headers 请求头
     * @param url 搜索地址
     * @param body 请求体
     * @param remote 是否走外网代理
     * @return 搜索响应
     */
    private ResponseEntity<String> exchangePostWithRetry(HttpHeaders headers, String url, JSONObject body, boolean remote) {
        RuntimeException last = null;
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                return exchangePost(headers, url, body, remote);
            }
            catch (HttpStatusCodeException ex) {
                if (!temporary(ex.getRawStatusCode()) || attempt == MAX_ATTEMPTS) {
                    throw ex;
                }
                int waitSeconds = waitSeconds(attempt);
                log.info("Sorsa暂时不可用，{}秒后重试，第{}次，HTTP {}", Integer.valueOf(waitSeconds), Integer.valueOf(attempt), Integer.valueOf(ex.getRawStatusCode()));
                sleep(waitSeconds);
                last = ex;
            }
            catch (IllegalStateException ex) {
                int status = statusCode(ex.getMessage());
                if (!temporary(status) || attempt == MAX_ATTEMPTS) {
                    throw ex;
                }
                int waitSeconds = waitSeconds(attempt);
                log.info("Sorsa暂时不可用，{}秒后重试，第{}次，HTTP {}", Integer.valueOf(waitSeconds), Integer.valueOf(attempt), Integer.valueOf(status));
                sleep(waitSeconds);
                last = ex;
            }
        }
        throw last;
    }

    private boolean temporary(int status) {
        return status == HttpStatus.BAD_GATEWAY.value()
                || status == HttpStatus.SERVICE_UNAVAILABLE.value()
                || status == HttpStatus.TOO_MANY_REQUESTS.value();
    }

    private int waitSeconds(int attempt) {
        int index = attempt - 1;
        if (index < 0) {
            index = 0;
        }
        if (index >= RETRY_WAIT_SECONDS.length) {
            index = RETRY_WAIT_SECONDS.length - 1;
        }
        return RETRY_WAIT_SECONDS[index];
    }

    private int statusCode(String message) {
        if (message == null) {
            return 0;
        }
        int index = message.indexOf("HTTP ");
        if (index < 0 || index + 8 > message.length()) {
            return 0;
        }
        try {
            return Integer.parseInt(message.substring(index + 5, index + 8));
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
            throw new IllegalStateException("Sorsa搜索被中断", ex);
        }
    }

    /**
     * 拉取X 的热门话题
     *
     * @param woeid
     * @return
     */
    private List<SorsaChannel.SorsaTrendsDto> loadTrends(Integer woeid, boolean remote) {

        if (woeid == null || woeid <= 1) {
            woeid = 1;
        }
        List<SorsaChannel.SorsaTrendsDto> trends = null;
        try {

            HttpHeaders headers = getHeaders();
            String url = TRENDS_URL + woeid;
            log.info("调用Sorsa搜索热点话题接口，请求地址： {}", url);
            ResponseEntity<String> response = exchangeGet(headers, url, remote);
            log.info("调用Sorsa搜索热点话题接口, 返回报文：{}", JSONObject.toJSONString(response));
            if (response.getStatusCode() != HttpStatus.OK && response.getStatusCode() != HttpStatus.CREATED) {
                throw new IllegalStateException("调用Sorsa搜索热点话题接口，HTTP " + response.getStatusCodeValue());
            }
            JSONObject jsonObject = JSONObject.parseObject(response.getBody());
            if (jsonObject == null) {
                throw new IllegalStateException("调用Sorsa搜索热点话题失败，响应无数据");
            }
            if (jsonObject.containsKey("trends")) {
                JSONArray jsonArray = jsonObject.getJSONArray("trends");
                if (!CollectionUtils.isEmpty(jsonArray)) {
                    trends = new ArrayList<>();
                    for (int i = 0; i < jsonArray.size(); i++) {
                        JSONObject json = jsonArray.getJSONObject(i);
                        SorsaChannel.SorsaTrendsDto trendsDto = new SorsaChannel.SorsaTrendsDto();
                        if (json.containsKey("name")) {
                            trendsDto.setName(json.getString("name"));
                        }
                        if (json.containsKey("query")) {
                            trendsDto.setName(json.getString("query"));
                        }
                        if (json.containsKey("url")) {
                            trendsDto.setName(json.getString("url"));
                        }
                        trends.add(trendsDto);
                    }
                }
            }
            ExternalDtoJson.convert(jsonObject, List.class);
        } catch (Exception ex) {
            if (remote) {
                throw new IllegalStateException("调用Sorsa搜索热点话题失败：" + PushUtils.safeText(ex.getMessage()), ex);
            }
            log.info("X 热门话题拉取失败，继续搜索，woeid={}，{}", woeid, PushUtils.safeText(ex.getMessage()));
        }
        return trends;
    }


    private FetchedItem toTweet(JSONObject tweet, String tags) {
        if (tweet == null) {
            return null;
        }
        String id = PushUtils.trimToNull(tweet.getString("id"));
        String fullText = PushUtils.trimToNull(tweet.getString("full_text"));
        if (id == null || fullText == null) {
            return null;
        }
        // 去掉正文里的链接，只保留可读文字
        String plain = HtmlUtils.plainText(fullText);
        if (plain.length() < 20) {
         log.info("帖子正文字数太少，不返回，id={}", id);
         return null;
        }
        String language = PushUtils.trimToNull(tweet.getString("lang"));
        List<MediaRefVO> media = collectMedia(fullText, tweet.getJSONArray("entities"));

        JSONObject user = tweet.getJSONObject("user");
        saveAuthor(user);

        String username = user == null ? null : PushUtils.trimToNull(user.getString("username"));
        String name = user == null ? null : PushUtils.trimToNull(user.getString("display_name"));

        FetchedItem item = new FetchedItem();
        item.setGuid("x:" + id);
        item.setLink(username == null
                ? "https://x.com/i/web/status/" + id
                : "https://x.com/" + username + "/status/" + id);

        int type = 1; //帖文类型，2为文章类型
        item.setType(type);
        /**
         * 如果是帖文类型，怎title,和 summary是不需要填的，
         * 不填的好处是：1、避免落库，占用空间
         * 2、翻译时，无需翻译，节省翻译资源
         */
        if(type != 1) {
            String title = HtmlUtils.title(plain);
            item.setTitle(title);
            item.setSummary(summary(title, tweet));
        }

        item.setContent(HtmlUtils.toHtml(plain, media));
        item.setOrginl(fullText);
        item.setPlainText(plain);
        item.setMediaRefs(media);
        item.setUsername(username);
        item.setAuthor(author(name, username));
        item.setLanguage(language);
        item.setTags(tags);

        item.setLikeCount(tweet.getInteger("likes_count"));
        item.setRetweetCount(tweet.getInteger("retweet_count"));
        item.setReplyCount(tweet.getInteger("reply_count"));
        item.setPublishedTime(publishedTime(tweet.getString("created_at")));

        return item;
    }

    /**
     * Sorsa 的 user.verified、protected 是布尔值，作者表里对应字段是 0/1。按字段写入，避免整段 JSON 按整数反序列化失败。
     *
     * @param user 帖文里的作者对象
     */
    private void saveAuthor(JSONObject user) {
        if (user == null) {
            return;
        }
        String username = PushUtils.trimToNull(user.getString("username"));
        if (username == null) {
            return;
        }
        ContentAuthor incoming = new ContentAuthor();
        incoming.setAuthorId(PushUtils.trimToNull(user.getString("id")));
        incoming.setUsername(username);
        incoming.setDisplayName(PushUtils.firstNonBlank(user.getString("display_name"), user.getString("name")));
        incoming.setProfileImageUrl(PushUtils.firstNonBlank(user.getString("profile_image_url"), user.getString("profile_image_url_https")));
        incoming.setDescription(user.getString("description"));
        incoming.setFavouritesCount(user.getInteger("favourites_count"));
        incoming.setFollowersCount(user.getInteger("followers_count"));
        incoming.setFollowingsCount(firstInteger(user, "followings_count", "friends_count"));
        incoming.setTweesCount(firstInteger(user, "tweets_count", "statuses_count"));
        incoming.setMediaCount(user.getInteger("media_count"));
        incoming.setLocation(user.getString("location"));
        incoming.setVerified(flag(user.get("verified"), user.get("is_blue_verified")));
        incoming.setIsProtected(flag(user.get("protected"), user.get("is_protected")));
        incoming.setPlateformType(ProviderTypeEnum.PROVIDER_X.getCode());

        ContentAuthor existing = contentAuthorService.findByAuthor(username, ProviderTypeEnum.PROVIDER_X.getCode());
        if (existing == null) {
            contentAuthorService.save(incoming);
            return;
        }
        existing.setAuthorId(incoming.getAuthorId());
        existing.setDisplayName(incoming.getDisplayName());
        existing.setProfileImageUrl(incoming.getProfileImageUrl());
        existing.setDescription(incoming.getDescription());
        existing.setFavouritesCount(incoming.getFavouritesCount());
        existing.setFollowersCount(incoming.getFollowersCount());
        existing.setFollowingsCount(incoming.getFollowingsCount());
        existing.setTweesCount(incoming.getTweesCount());
        existing.setMediaCount(incoming.getMediaCount());
        existing.setLocation(incoming.getLocation());
        existing.setVerified(incoming.getVerified());
        existing.setIsProtected(incoming.getIsProtected());
        contentAuthorService.update(existing);
    }

    /**
     * 把 Sorsa 的 true/false 或 0/1 收成作者表使用的整数。都没有时返回 null。
     *
     * @return 1、0，或 null
     */
    private Integer firstInteger(JSONObject user, String firstKey, String secondKey) {
        Integer first = user.getInteger(firstKey);
        if (first != null) {
            return first;
        }
        return user.getInteger(secondKey);
    }

    private Integer flag(Object... values) {
        if (values == null) {
            return null;
        }
        for (int i = 0; i < values.length; i++) {
            Object value = values[i];
            if (value == null) {
                continue;
            }
            if (value instanceof Boolean) {
                return Boolean.TRUE.equals(value) ? Integer.valueOf(1) : Integer.valueOf(0);
            }
            if (value instanceof Number) {
                return ((Number) value).intValue() == 0 ? Integer.valueOf(0) : Integer.valueOf(1);
            }
            String text = PushUtils.trimToNull(String.valueOf(value));
            if (text == null) {
                continue;
            }
            if ("true".equalsIgnoreCase(text) || "1".equals(text)) {
                return Integer.valueOf(1);
            }
            if ("false".equalsIgnoreCase(text) || "0".equals(text)) {
                return Integer.valueOf(0);
            }
        }
        return null;
    }

    public HttpHeaders getHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.add("ApiKey", apiKey);
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }



    // 每页最多返回 20 条
//    @Data
//    public class SorsaSearchParam {
//        private String query;
//        private String nextCursor;
//        private String order;
//
//    }

    @Data
    public class SorsaTrendsDto {
        private String query;
        private String name;
        private String url;
    }

}
