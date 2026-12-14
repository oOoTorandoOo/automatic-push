package com.yshan.push.assets.fetch.api.xchannel;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yshan.push.assets.entity.ContentAuthor;
import com.yshan.push.assets.entity.ContentSource;
import com.yshan.push.enums.XSearchChannelEnum;
import com.yshan.push.enums.ProviderTypeEnum;
import com.yshan.push.assets.fetch.FetchedItem;
import com.yshan.push.http.RemoteHttpGateway;
import com.yshan.push.assets.service.ContentAuthorService;
import com.yshan.push.utils.HtmlUtils;
import com.yshan.push.utils.PushUtils;
import com.yshan.push.assets.vo.MediaRefVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URLEncoder;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Component
public abstract class XChannelService {

    private static final Pattern URL_PATTERN = Pattern.compile("https?://[^\\s<>\"']+");
    /** X 网页时间，Sorsa、TwexAPI、TwitterAPI.io、Apify 都可能返回这种格式。 */
    private static final String X_DATE_PATTERN = "EEE MMM dd HH:mm:ss Z yyyy";
    private static final String[] ISO_DATE_PATTERNS = new String[] {
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ssXXX"
    };
    /** 各渠道共用的默认热帖搜索语句。 */
    protected static final String DEFAULT_HOT_QUERY = "(AI OR #AI OR OpenAI OR ChatGPT OR Claude OR DeepSeek OR LLM OR \"Artificial Intelligence\") min_faves:300 min_replies:20 -filter:retweets -filter:replies (lang:en OR lang:zh)";

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private RemoteHttpGateway remoteHttpGateway;

    @Autowired
    private ContentAuthorService contentAuthorService;

    public abstract XSearchChannelEnum channelType();

    public abstract List<FetchedItem> searchRecent(ContentSource source);

    public JSONObject readConfig(ContentSource source) {
        String raw = source.getSourceConfig();
        if (raw == null || raw.trim().isEmpty()) {
            return new JSONObject();
        }
        try {
            JSONObject json = JSON.parseObject(raw);
            if (json == null) {
                throw new IllegalStateException("source_config不是合法JSON");
            }
            return json;
        }
        catch (IllegalStateException ex) {
            throw ex;
        }
        catch (Exception ex) {
            throw new IllegalStateException("source_config不是合法JSON", ex);
        }
    }

    /**
     * 解析帖文发布时间。先按 X 的 Ruby 日期，再按 ISO-8601。
     *
     * @param createdAt 渠道返回的时间字符串
     * @return 解析结果，无法识别时返回 null
     */
    public Date publishedTime(String createdAt) {
        String value = PushUtils.trimToNull(createdAt);
        if (value == null) {
            return null;
        }
        Date parsed = parseDate(value, X_DATE_PATTERN, TimeZone.getTimeZone("UTC"));
        if (parsed != null) {
            return parsed;
        }
        for (int i = 0; i < ISO_DATE_PATTERNS.length; i++) {
            parsed = parseDate(value, ISO_DATE_PATTERNS[i], TimeZone.getTimeZone("UTC"));
            if (parsed != null) {
                return parsed;
            }
        }
        log.warn("帖文发布时间无法解析，created_at={}", value);
        return null;
    }

    /**
     * 把 source_config.order 映射成各家接口的 Latest / Top。
     *
     * @param config 内容源配置
     * @return Latest 或 Top
     */
    public String sortMode(JSONObject config) {
        String order = PushUtils.stringValue(config, "order", "latest");
        if ("popular".equalsIgnoreCase(order) || "top".equalsIgnoreCase(order)) {
            return "Top";
        }
        return "Latest";
    }

    /**
     * 读取搜索语句，缺省使用默认热帖语句。
     *
     * @param config 内容源配置
     * @param channel 渠道名称，写入失败信息
     * @return 搜索语句
     */
    public String requireQuery(JSONObject config, String channel) {
        String query = PushUtils.stringValue(config, "query", DEFAULT_HOT_QUERY);
        if (PushUtils.trimToNull(query) == null) {
            throw new IllegalStateException(channel + "搜索失败，query参数缺失");
        }
        return query;
    }

    /**
     * 调用渠道前确认密钥已配置。密钥只存在配置里，不写入日志。
     *
     * @param apiKey 密钥
     * @param property 配置项名称
     */
    public void requireApiKey(String apiKey, String property) {
        if (PushUtils.trimToNull(apiKey) == null) {
            throw new IllegalStateException("搜索失败，未配置" + property);
        }
    }

    /**
     * 把查询参数编码进 URL。空格使用 %20，避免 RestTemplate 把加号再编码一次。
     *
     * @param value 原始参数
     * @return 编码后的参数
     */
    public String encodeQuery(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8").replace("+", "%20");
        }
        catch (UnsupportedEncodingException ex) {
            throw new IllegalStateException("搜索参数编码失败", ex);
        }
    }

    /**
     * 各渠道帖文转成统一素材。guid 使用 x:{id}，同一条帖子换渠道也不会重复入库。
     *
     * @param id 帖文 id
     * @param fullText 正文
     * @param language 语言
     * @param username 作者用户名
     * @param name 作者显示名
     * @param entities 图片和视频实体，字段为 type、link、preview
     * @param likes 点赞数
     * @param retweets 转发数
     * @param replies 回复数
     * @param createdAt 发布时间
     * @param tags 搜索语句
     * @return 素材，正文为空时返回 null
     */
    public FetchedItem toFetchedItem(String id, String fullText, String language, String username, String name,
            JSONArray entities, Integer likes, Integer retweets, Integer replies, String createdAt, String tags) {
        id = PushUtils.trimToNull(id);
        fullText = PushUtils.trimToNull(fullText);
        if (id == null || fullText == null) {
            return null;
        }
        String plain = HtmlUtils.plainText(fullText);
        /**
         * 字数太少，过滤
         */
        if (plain.length() < 20) {
            return null;
        }
        username = PushUtils.trimToNull(username);
        name = PushUtils.trimToNull(name);
        List<MediaRefVO> media = collectMedia(fullText, entities);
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
            item.setTitle(title); //帖文不需要标题，标题会被正文覆盖
            item.setSummary(summary(title, null));
        }
        item.setContent(HtmlUtils.toHtml(plain, media));
        item.setOrginl(fullText);
        item.setPlainText(plain);
        item.setMediaRefs(media);
        item.setUsername(username);
        item.setAuthor(author(name, username));
        item.setLanguage(PushUtils.trimToNull(language));
        item.setTags(tags);
        item.setLikeCount(likes);
        item.setRetweetCount(retweets);
        item.setReplyCount(replies);
        item.setPublishedTime(publishedTime(createdAt));
        return item;
    }

    /**
     * 按用户名写入或更新 X 作者。作者 id 是雪花长整型，不写入 Integer 字段。
     *
     * @param username 用户名
     * @param displayName 显示名
     * @param profileImageUrl 头像
     * @param description 简介
     * @param favouritesCount 收藏数
     * @param followingsCount 关注数
     * @param followersCount 粉丝数
     * @param tweetsCount 帖文数
     */
    public void saveAuthor(String authorId, String username, String displayName, String profileImageUrl, String description,
            Integer favouritesCount, Integer followingsCount, Integer followersCount, Integer tweetsCount) {
        try {
            username = PushUtils.trimToNull(username);
            if (username == null) {
                return;
            }
            ContentAuthor existing = contentAuthorService.findByAuthor(username, ProviderTypeEnum.PROVIDER_X.getCode());
            if (existing == null) {
                ContentAuthor created = new ContentAuthor();
                created.setAuthorId(StringUtils.isNotBlank(authorId) ? authorId : "0");
                created.setUsername(username);
                created.setDisplayName(displayName);
                created.setProfileImageUrl(profileImageUrl);
                created.setDescription(description);
                created.setFavouritesCount(favouritesCount);
                created.setFollowingsCount(followingsCount);
                created.setFollowersCount(followersCount);
                created.setTweesCount(tweetsCount);
                created.setPlateformType(ProviderTypeEnum.PROVIDER_X.getCode());
                contentAuthorService.save(created);
                return;
            }
            existing.setDisplayName(displayName);
            existing.setProfileImageUrl(profileImageUrl);
            existing.setDescription(description);
            existing.setFavouritesCount(favouritesCount);
            existing.setFollowingsCount(followingsCount);
            existing.setFollowersCount(followersCount);
            existing.setTweesCount(tweetsCount);
            contentAuthorService.update(existing);
        } catch (Exception ex) {
            log.info("保存 X 作者失败，username=" + username, ex);
        }
    }

    /**
     * 从不同渠道的 media 数组抽出图片和视频直链。
     *
     * @param media 渠道原始媒体数组
     * @return Sorsa 同款实体数组
     */
    public JSONArray mediaEntities(JSONArray media) {
        JSONArray entities = new JSONArray();
        if (media == null || media.isEmpty()) {
            return entities;
        }
        for (int i = 0; i < media.size(); i++) {
            JSONObject item = media.getJSONObject(i);
            if (item == null) {
                continue;
            }
            String type = PushUtils.firstNonBlank(item.getString("type"), item.getString("media_type"));
            String link = PushUtils.firstNonBlank(item.getString("media_url_https"), item.getString("mediaUrlHttps"),
                    item.getString("mediaUrl"), item.getString("expandedUrl"), item.getString("expanded_url"),
                    item.getString("url"));
            String video = bestVideo(item);
            if (video != null) {
                link = video;
                if (type == null) {
                    type = "video";
                }
            }
            String preview = PushUtils.firstNonBlank(item.getString("preview"), item.getString("thumbnail"),
                    item.getString("media_url_https"), item.getString("mediaUrlHttps"));
            JSONObject entity = new JSONObject();
            entity.put("type", type);
            entity.put("link", link);
            entity.put("preview", preview);
            entities.add(entity);
        }
        return entities;
    }

    /**
     * 帖文上的媒体数组。兼容 media、extendedEntities.media 和 entities.media。
     *
     * @param tweet 帖文
     * @return 媒体数组，没有时返回 null
     */
    public JSONArray tweetMedia(JSONObject tweet) {
        if (tweet == null) {
            return null;
        }
        JSONArray media = tweet.getJSONArray("media");
        if (media != null && !media.isEmpty()) {
            return media;
        }
        JSONObject extended = tweet.getJSONObject("extendedEntities");
        if (extended == null) {
            extended = tweet.getJSONObject("extended_entities");
        }
        if (extended != null && extended.getJSONArray("media") != null) {
            return extended.getJSONArray("media");
        }
        JSONObject entities = tweet.getJSONObject("entities");
        if (entities != null) {
            return entities.getJSONArray("media");
        }
        return null;
    }

    /**
     * Sorsa 处理后的摘要，包含文本和计数信息
     */
    public String summary(String text, JSONObject tweet) {
        StringBuilder builder = new StringBuilder();
        if (text != null) {
            builder.append(text);

        }
        return builder.length() == 0 ? null : builder.toString();
    }

    public String author(String name, String username) {
        if (name != null) {
            return name;
        }
        if (username != null) {
            return "@" + username;
        }
        return null;
    }

    /**
     * 先用 entities 里的类型判断图片和视频，再补上正文里没被实体覆盖的直链。
     */
    public List<MediaRefVO> collectMedia(String fullText, JSONArray entities) {
        Map<String, MediaRefVO> media = new LinkedHashMap<String, MediaRefVO>();
        if (entities != null) {
            for (int i = 0; i < entities.size(); i++) {
                JSONObject entity = entities.getJSONObject(i);
                if (entity == null) {
                    continue;
                }
                String type = PushUtils.trimToNull(entity.getString("type"));
                String link = HtmlUtils.trimUrl(entity.getString("link"));
                String preview = HtmlUtils.trimUrl(entity.getString("preview"));
                addMedia(media, link, preview, type);
            }
        }
        Matcher matcher = URL_PATTERN.matcher(fullText);
        while (matcher.find()) {
            addMedia(media, HtmlUtils.trimUrl(matcher.group()), null, null);
        }
        return new ArrayList<MediaRefVO>(media.values());
    }

    public void addMedia(Map<String, MediaRefVO> media, String link, String preview, String type) {
        if (link == null) {
            return;
        }
        if (HtmlUtils.videoUrl(link) || "video".equalsIgnoreCase(type) || "animated_gif".equalsIgnoreCase(type)) {
            if (!media.containsKey(link)) {
                media.put(link, new MediaRefVO("video", link, HtmlUtils.imageUrl(preview) ? preview : null));
            }
            return;
        }
        String image = HtmlUtils.imageUrl(link) ? link : (HtmlUtils.imageUrl(preview) ? preview : null);
        if (image != null) {
            if (!media.containsKey(image)) {
                media.put(image, new MediaRefVO("image", image, null));
            }
            return;
        }
        if (("photo".equalsIgnoreCase(type) || "image".equalsIgnoreCase(type))) {
            return;
        }
        if (!media.containsKey(link)) {
            media.put(link, new MediaRefVO("link", link, null));
        }
    }



    /**
     * 正文在第一段，后面是图片和视频。只替换第一段，保留媒体标签。
     */
    public String replacePlainParagraph(String html, String article) {
        String paragraph = "<p>" + HtmlUtils.escapeHtml(article).replace("\n", "<br>") + "</p>";
        if (html != null && html.startsWith("<p>")) {
            int end = html.indexOf("</p>");
            if (end >= 0) {
                return paragraph + html.substring(end + "</p>".length());
            }
        }
        return paragraph;
    }

    public ResponseEntity<String> requireSuccess(ResponseEntity<String> response, String action) {
        int status = response.getStatusCodeValue();
        if (status != HttpStatus.OK.value() && status != HttpStatus.CREATED.value()) {
            throw new IllegalStateException(action + "，HTTP " + status);
        }
        return response;
    }

    /**
     * Post 请求
     *
     * @param url
     * @param jsonObject
     * @return
     */
    public ResponseEntity<String> exchangePost(HttpHeaders headers, String url, JSONObject jsonObject, boolean remote) {
        if (remote) {
            return requireSuccess(remoteHttpGateway.post(url, headers, jsonObject), "调用X渠道接口失败");
        }
        // 使用HttpHeaders创建HttpEntity对象
        HttpEntity<String> entity = new HttpEntity<>(jsonObject.toJSONString(), headers);
        // String 重载会把已经编码的 %20 再编成 %2520，X 解码后空格仍是字面量 %20，query 里的冒号就会报错。
        URI uri = URI.create(url);
        // 发送POST请求
        return restTemplate.exchange(uri, HttpMethod.POST, entity, String.class);

    }

    /**
     * get 请求
     *
     * @param url
     * @return
     */
    public ResponseEntity<String> exchangeGet(HttpHeaders headers, String url, boolean remote) {
        if (remote) {
            return requireSuccess(remoteHttpGateway.get(url, headers), "调用X渠道接口失败");
        }
        // headers.add("User-Agent", "automatic-push-x/1.0");
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        // String 重载会把已经编码的 %20 再编成 %2520，X 解码后空格仍是字面量 %20，query 里的冒号就会报错。
        URI uri = URI.create(url);
        return restTemplate.exchange(uri, HttpMethod.GET, entity, String.class);
    }

    private Date parseDate(String value, String pattern, TimeZone zone) {
        try {
            SimpleDateFormat format = new SimpleDateFormat(pattern, Locale.US);
            format.setLenient(false);
            format.setTimeZone(zone);
            return format.parse(value);
        }
        catch (ParseException ex) {
            return null;
        }
    }

    private String bestVideo(JSONObject item) {
        JSONObject videoInfo = item.getJSONObject("video_info");
        if (videoInfo == null) {
            videoInfo = item.getJSONObject("videoInfo");
        }
        if (videoInfo == null) {
            return null;
        }
        JSONArray variants = videoInfo.getJSONArray("variants");
        if (variants == null || variants.isEmpty()) {
            return null;
        }
        String best = null;
        int bitrate = -1;
        for (int i = 0; i < variants.size(); i++) {
            JSONObject variant = variants.getJSONObject(i);
            if (variant == null) {
                continue;
            }
            String url = PushUtils.firstNonBlank(variant.getString("url"), variant.getString("src"));
            if (url == null || url.indexOf(".mp4") < 0) {
                continue;
            }
            Integer current = variant.getInteger("bitrate");
            int value = current == null ? 0 : current.intValue();
            if (value >= bitrate) {
                bitrate = value;
                best = url;
            }
        }
        return best;
    }

    private JSONObject parseBody(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        try {
            return JSON.parseObject(raw);
        }
        catch (Exception ex) {
            return null;
        }
    }

    private String errorMessage(String raw) {
        JSONObject json = parseBody(raw);
        if (json != null) {
            String detail = PushUtils.trimToNull(json.getString("detail"));
            if (detail != null) {
                return PushUtils.safeText(detail);
            }
            String message = PushUtils.trimToNull(json.getString("message"));
            if (message != null) {
                return PushUtils.safeText(message);
            }
            JSONObject error = json.getJSONObject("error");
            if (error != null && PushUtils.trimToNull(error.getString("message")) != null) {
                return PushUtils.safeText(error.getString("message"));
            }
            JSONArray errors = json.getJSONArray("errors");
            if (errors != null && !errors.isEmpty() && errors.getJSONObject(0) != null) {
                JSONObject first = errors.getJSONObject(0);
                String fromErrors = PushUtils.firstNonBlank(first.getString("message"), first.getString("detail"), first.getString("title"));
                if (fromErrors != null) {
                    return PushUtils.safeText(fromErrors);
                }
            }
            String title = PushUtils.trimToNull(json.getString("title"));
            if (title != null) {
                return PushUtils.safeText(title);
            }
        }
        String plain = PushUtils.trimToNull(raw);
        if (plain == null) {
            return "X 未返回错误信息";
        }
        if (plain.length() > 300) {
            plain = plain.substring(0, 300);
        }
        return PushUtils.safeText(plain);
    }

}
