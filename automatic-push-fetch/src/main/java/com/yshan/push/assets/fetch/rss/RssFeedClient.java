package com.yshan.push.assets.fetch.rss;

import com.rometools.rome.feed.synd.SyndCategory;
import com.rometools.rome.feed.synd.SyndContent;
import com.rometools.rome.feed.synd.SyndEntry;
import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.feed.synd.SyndPerson;
import com.rometools.rome.io.SyndFeedInput;
import com.yshan.push.http.RemoteHttpGateway;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLSocketFactory;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 按内容源地址拉取 RSS/Atom，并解析为条目。支持 ETag、Last-Modified 条件请求。
 */
@Slf4j
@Component
public class RssFeedClient {

    @Autowired
    private RemoteHttpGateway remoteHttpGateway;

    private static final int CONNECT_TIMEOUT_MS = 10_000;
    private static final int READ_TIMEOUT_MS = 20_000;
    private static final int MAX_BYTES = 2 * 1024 * 1024;
    private static final String USER_AGENT = "automatic-push-rss/1.0";
    private static final Pattern ENCODING_PATTERN = Pattern.compile("encoding\\s*=\\s*['\"]([^'\"]+)['\"]", Pattern.CASE_INSENSITIVE);
    private static final Pattern CHARSET_PATTERN = Pattern.compile("charset\\s*=\\s*['\"]?([^;'\"]+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern ITEM_PATTERN = Pattern.compile("(?is)<item\\b[^>]*>(.*?)</item>");
    private static final Pattern RSS_OPEN_PATTERN = Pattern.compile("(?is)<rss\\b([^>]*)>");
    private static final Pattern ERROR_LINE_PATTERN = Pattern.compile("line (\\d+)");
    private static final Pattern PUB_DATE_PATTERN = Pattern.compile("(?is)<pubDate[^>]*>(?:<!\\[CDATA\\[)?\\s*(.*?)\\s*(?:\\]\\]>)?</pubDate>");
    private static final Pattern LINK_PATTERN = Pattern.compile("(?is)<link[^>]*>(?:<!\\[CDATA\\[)?\\s*(.*?)\\s*(?:\\]\\]>)?</link>");
    private static final Pattern GUID_PATTERN = Pattern.compile("(?is)<guid\\b[^>]*>(?:<!\\[CDATA\\[)?\\s*(.*?)\\s*(?:\\]\\]>)?</guid>");
    private static final String[] PUB_DATE_FORMATS = {
            "EEE, dd MMM yyyy HH:mm:ss Z",
            "EEE, dd MMM yyyy HH:mm:ss z",
            "EEE, dd MMM yyyy HH:mm:ss",
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ssZ",
            "yyyy-MM-dd'T'HH:mm:ss",
            "yyyy/MM/dd HH:mm:ss",
            "yyyy-MM-dd"
    };

    public RssFeedSnapshot fetch(String sourceUrl, String fetchCursor) {
        return fetch(sourceUrl, fetchCursor, USER_AGENT);
    }

    public RssFeedSnapshot fetch(String sourceUrl, String fetchCursor, String userAgent) {
        return fetch(sourceUrl, fetchCursor, userAgent, null, CONNECT_TIMEOUT_MS, READ_TIMEOUT_MS);
    }

    /**
     * 只给这一次请求使用代理和超时。proxy 为空时与 {@link #fetch(String, String, String)} 一样直连。
     */
    public RssFeedSnapshot fetch(String sourceUrl, String fetchCursor, String userAgent, Proxy proxy,
                                 int connectTimeoutMs, int readTimeoutMs) {
        return fetch(sourceUrl, fetchCursor, userAgent, proxy, connectTimeoutMs, readTimeoutMs, null);
    }

    /**
     * extraHeaders 只加在这一次请求上，可覆盖 Accept 或补充 Accept-Language。为空时请求头与原来一致。
     */
    public RssFeedSnapshot fetch(String sourceUrl, String fetchCursor, String userAgent, Proxy proxy,
                                 int connectTimeoutMs, int readTimeoutMs, Map<String, String> extraHeaders) {
        return fetch(sourceUrl, fetchCursor, userAgent, proxy, connectTimeoutMs, readTimeoutMs, extraHeaders, false);
    }

    /**
     * tls12Only 为 true 时，只把这一次 HTTPS 握手限制为 TLSv1.2，证书校验不变，也不改其他 RSS 请求。
     */
    public RssFeedSnapshot fetch(String sourceUrl, String fetchCursor, String userAgent, Proxy proxy,
                                 int connectTimeoutMs, int readTimeoutMs, Map<String, String> extraHeaders,
                                 boolean tls12Only) {
        return fetch(sourceUrl, fetchCursor, userAgent, proxy, connectTimeoutMs, readTimeoutMs,
                extraHeaders, tls12Only, false);
    }

    /**
     * remote 为 true 时经 RemoteHttpService 拉取，不走本机连接。HttpParam 不带响应头字段，
     * 能从外网响应里读到 ETag、Last-Modified、Content-Type 就用于条件请求，读不到则记录日志并解析正文。
     */
    public RssFeedSnapshot fetch(String sourceUrl, String fetchCursor, String userAgent, Proxy proxy,
                                 int connectTimeoutMs, int readTimeoutMs, Map<String, String> extraHeaders,
                                 boolean tls12Only, boolean remote) {
        if (remote) {
            try {
                return fetchRemote(sourceUrl, fetchCursor, userAgent, extraHeaders);
            }
            catch (Exception ex) {
                log.info("----拉取RSS异常:{}", ex.getMessage());
                throw new IllegalStateException("拉取RSS失败：" + ex.getMessage(), ex);
            }
        }
        HttpURLConnection connection = null;
        try {
            FetchCursor cursor = FetchCursor.parse(fetchCursor);
            connection = open(sourceUrl, cursor, userAgent, proxy, connectTimeoutMs, readTimeoutMs, extraHeaders, tls12Only);
            int status = connection.getResponseCode();
            if (status == HttpURLConnection.HTTP_NOT_MODIFIED) {
                return RssFeedSnapshot.notModified(connection.getHeaderField("ETag"), connection.getHeaderField("Last-Modified"));
            }
            if (status < 200 || status >= 300) {
                throw new IllegalStateException("RSS请求失败，HTTP " + status);
            }
            byte[] body = readLimited(connection.getInputStream());
            List<RssFeedEntry> entries = parse(body, connection.getContentType());
            return RssFeedSnapshot.ok(entries, connection.getHeaderField("ETag"), connection.getHeaderField("Last-Modified"));
        } catch (Exception ex) {
            log.info("----拉取RSS异常:{}", ex.getMessage());
            throw new IllegalStateException("拉取RSS失败：" + ex.getMessage(), ex);
        }
        finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private HttpURLConnection open(String sourceUrl, FetchCursor cursor, String userAgent, Proxy proxy,
                                   int connectTimeoutMs, int readTimeoutMs, Map<String, String> extraHeaders,
                                   boolean tls12Only) throws IOException {
        URL url = new URL(sourceUrl);
        HttpURLConnection connection = proxy == null
                ? (HttpURLConnection) url.openConnection()
                : (HttpURLConnection) url.openConnection(proxy);
        if (connection instanceof HttpsURLConnection) {
            SSLSocketFactory factory = tls12Only ? RssTrust.tls12SocketFactory() : RssTrust.socketFactory();
            ((HttpsURLConnection) connection).setSSLSocketFactory(factory);
        }
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(connectTimeoutMs);
        connection.setReadTimeout(readTimeoutMs);
        connection.setInstanceFollowRedirects(true);
        connection.setRequestProperty("User-Agent", userAgent == null || userAgent.trim().isEmpty() ? USER_AGENT : userAgent);
        connection.setRequestProperty("Accept", "application/rss+xml, application/atom+xml, application/xml, text/xml, */*");
        if (extraHeaders != null) {
            for (Map.Entry<String, String> header : extraHeaders.entrySet()) {
                if (header.getKey() == null || header.getValue() == null || header.getValue().trim().isEmpty()) {
                    continue;
                }
                connection.setRequestProperty(header.getKey(), header.getValue());
            }
        }
        if (cursor.getEtag() != null) {
            connection.setRequestProperty("If-None-Match", cursor.getEtag());
        }
        if (cursor.getLastModified() != null) {
            connection.setRequestProperty("If-Modified-Since", cursor.getLastModified());
        }
        return connection;
    }

    private RssFeedSnapshot fetchRemote(String sourceUrl, String fetchCursor, String userAgent,
                                        Map<String, String> extraHeaders) throws Exception {
        FetchCursor cursor = FetchCursor.parse(fetchCursor);
        HttpHeaders headers = new HttpHeaders();
        headers.set("User-Agent", userAgent == null || userAgent.trim().isEmpty() ? USER_AGENT : userAgent);
        headers.set("Accept", "application/rss+xml, application/atom+xml, application/xml, text/xml, */*");
        if (extraHeaders != null) {
            for (Map.Entry<String, String> header : extraHeaders.entrySet()) {
                if (header.getKey() == null || header.getValue() == null || header.getValue().trim().isEmpty()) {
                    continue;
                }
                headers.set(header.getKey(), header.getValue());
            }
        }
        boolean conditional = cursor.getEtag() != null || cursor.getLastModified() != null;
        if (cursor.getEtag() != null) {
            headers.set("If-None-Match", cursor.getEtag());
        }
        if (cursor.getLastModified() != null) {
            headers.set("If-Modified-Since", cursor.getLastModified());
        }
        ResponseEntity<String> response = remoteHttpGateway.get(sourceUrl, headers);
        int status = response.getStatusCodeValue();
        String etag = response.getHeaders().getFirst("ETag");
        String lastModified = response.getHeaders().getFirst("Last-Modified");
        if (conditional && etag == null && lastModified == null && status != HttpURLConnection.HTTP_NOT_MODIFIED) {
            log.info("外网HTTP未带回 ETag 和 Last-Modified，条件请求无法判断未修改，继续解析正文");
        }
        if (status == HttpURLConnection.HTTP_NOT_MODIFIED) {
            return RssFeedSnapshot.notModified(etag, lastModified);
        }
        if (status < 200 || status >= 300) {
            throw new IllegalStateException("RSS请求失败，HTTP " + status);
        }
        String xml = response.getBody() == null ? "" : response.getBody();
        if (xml.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES) {
            throw new IllegalStateException("RSS响应超过2MB");
        }
        List<RssFeedEntry> entries = parseXml(sanitizeXml(xml));
        return RssFeedSnapshot.ok(entries, etag, lastModified);
    }

    private List<RssFeedEntry> parse(byte[] body, String contentType) throws Exception {
        return parseXml(sanitizeXml(new String(body, detectCharset(body, contentType))));
    }

    private List<RssFeedEntry> parseXml(String xml) throws Exception {
        String cleaned = repairAmpersands(sanitizeXml(xml));
        try {
            return readFeed(cleaned);
        }
        catch (Exception ex) {
            if (!recoverable(ex)) {
                throw ex;
            }
            String recovered = recoverItems(cleaned);
            if (recovered == null) {
                throw ex;
            }
            log.info("RSS文档不完整，错误行{}，已保留完整条目后继续解析", errorLine(ex));
            try {
                return readFeed(recovered);
            }
            catch (Exception again) {
                List<RssFeedEntry> entries = readItemsOneByOne(cleaned);
                if (entries.isEmpty()) {
                    throw ex;
                }
                log.info("RSS逐条解析完成，保留{}条", Integer.valueOf(entries.size()));
                return entries;
            }
        }
    }

    private List<RssFeedEntry> readFeed(String xml) throws Exception {
        Map<String, String> pubDates = indexPubDates(xml);
        SyndFeedInput input = new SyndFeedInput();
        input.setAllowDoctypes(false);
        SyndFeed feed = input.build(new StringReader(xml));
        String feedAuthor = feed.getAuthor();
        String language = feed.getLanguage();
        List<SyndEntry> syndEntries = feed.getEntries();
        if (syndEntries == null || syndEntries.isEmpty()) {
            return Collections.emptyList();
        }
        List<RssFeedEntry> entries = new ArrayList<RssFeedEntry>(syndEntries.size());
        for (SyndEntry syndEntry : syndEntries) {
            entries.add(toEntry(syndEntry, feedAuthor, language, pubDates));
        }
        return entries;
    }

    private RssFeedEntry toEntry(SyndEntry syndEntry, String feedAuthor, String language, Map<String, String> pubDates) {
        RssFeedEntry entry = new RssFeedEntry();
        entry.setGuid(trimToNull(syndEntry.getUri()));
        entry.setLink(trimToNull(syndEntry.getLink()));
        entry.setTitle(plain(syndEntry.getTitle()));
        entry.setSummary(plain(contentValue(syndEntry.getDescription())));
//        entry.setContent(plain(firstContent(syndEntry.getContents(), syndEntry.getDescription())));
        entry.setContent(firstContent(syndEntry.getContents(), syndEntry.getDescription()));

        entry.setAuthor(firstNonBlank(syndEntry.getAuthor(), personName(syndEntry.getAuthors()), feedAuthor));
        entry.setLanguage(trimToNull(language));
        entry.setTags(joinCategories(syndEntry.getCategories()));
        entry.setPublishedTime(publishedTime(syndEntry, pubDates));
        return entry;
    }

    /**
     * Rome 只把 RFC 822 的 pubDate 放进 publishedDate。36氪等源的 pubDate 常常是
     * yyyy-MM-dd HH:mm:ss，解析失败后 publishedDate 为空，这里再按原文解析。
     */
    private Date publishedTime(SyndEntry syndEntry, Map<String, String> pubDates) {
        Date parsed = firstDate(syndEntry.getPublishedDate(), syndEntry.getUpdatedDate());
        if (parsed != null) {
            return parsed;
        }
        String raw = pubDate(pubDates, syndEntry.getUri());
        if (raw == null) {
            raw = pubDate(pubDates, syndEntry.getLink());
        }
        return parsePubDate(raw);
    }

    private Map<String, String> indexPubDates(String xml) {
        Map<String, String> dates = new HashMap<String, String>();
        if (xml == null || xml.isEmpty()) {
            return dates;
        }
        Matcher items = ITEM_PATTERN.matcher(xml);
        while (items.find()) {
            String item = items.group(1);
            Matcher pubDate = PUB_DATE_PATTERN.matcher(item);
            if (!pubDate.find()) {
                continue;
            }
            String value = trimToNull(pubDate.group(1));
            if (value == null) {
                continue;
            }
            putPubDate(dates, firstTag(GUID_PATTERN, item), value);
            putPubDate(dates, firstTag(LINK_PATTERN, item), value);
        }
        return dates;
    }

    private void putPubDate(Map<String, String> dates, String key, String value) {
        if (key != null) {
            dates.put(key, value);
        }
    }

    private String firstTag(Pattern pattern, String item) {
        Matcher matcher = pattern.matcher(item);
        if (!matcher.find()) {
            return null;
        }
        return trimToNull(matcher.group(1));
    }

    private String pubDate(Map<String, String> pubDates, String key) {
        if (pubDates == null || key == null) {
            return null;
        }
        return pubDates.get(key.trim());
    }

    private Date parsePubDate(String raw) {
        String value = trimToNull(raw);
        if (value == null) {
            return null;
        }
        for (String pattern : PUB_DATE_FORMATS) {
            try {
                SimpleDateFormat format = new SimpleDateFormat(pattern, Locale.US);
                format.setLenient(false);
                format.setTimeZone(TimeZone.getTimeZone("Asia/Shanghai"));
                return format.parse(value);
            }
            catch (ParseException ex) {
                // 换下一种日期格式继续尝试
            }
        }
        log.info("RSS pubDate无法解析：{}", value);
        return null;
    }

    private String firstContent(List<SyndContent> contents, SyndContent description) {
        if (contents != null) {
            for (SyndContent content : contents) {
                String value = contentValue(content);
                if (value != null) {
                    return value;
                }
            }
        }
        return contentValue(description);
    }

    private String contentValue(SyndContent content) {
        if (content == null) {
            return null;
        }
        return content.getValue();
    }

    private String personName(List<SyndPerson> authors) {
        if (authors == null || authors.isEmpty() || authors.get(0) == null) {
            return null;
        }
        return authors.get(0).getName();
    }

    private String joinCategories(List<SyndCategory> categories) {
        if (categories == null || categories.isEmpty()) {
            return null;
        }
        StringBuilder builder = new StringBuilder();
        for (SyndCategory category : categories) {
            if (category == null || category.getName() == null || category.getName().trim().isEmpty()) {
                continue;
            }
            if (builder.length() > 0) {
                builder.append(',');
            }
            builder.append(category.getName().trim());
        }
        return builder.length() == 0 ? null : builder.toString();
    }

    private Date firstDate(Date published, Date updated) {
        return published != null ? published : updated;
    }

    private String plain(String html) {
        if (html == null) {
            return null;
        }
        String text = html
                .replaceAll("(?is)<script[^>]*>.*?</script>", " ")
                .replaceAll("(?is)<style[^>]*>.*?</style>", " ")
                .replaceAll("(?is)<[^>]+>", " ")
                .replace("&nbsp;", " ")
                .replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .replace("&#39;", "'");
        text = text.replaceAll("\\s+", " ").trim();
        return text.isEmpty() ? null : text;
    }

    private String firstNonBlank(String... values) {
        if (values == null) {
            return null;
        }
        for (String value : values) {
            String trimmed = trimToNull(value);
            if (trimmed != null) {
                return trimmed;
            }
        }
        return null;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    /**
     * 响应在最后一个 item 处被截断时，Xerces 会报文档结构没有在同一个实体内结束。
     * 只保留已经闭合的 item，补上 channel 和 rss 结束标记后再解析。
     */
    private boolean recoverable(Exception ex) {
        String message = ex.getMessage();
        if (message == null) {
            return false;
        }
        return message.contains("同一个实体")
                || message.contains("same entity")
                || message.contains("must be terminated")
                || message.contains("Premature EOF")
                || message.contains("文件提前结束");
    }

    private String errorLine(Exception ex) {
        String message = ex.getMessage();
        if (message == null) {
            return "未知";
        }
        Matcher matcher = ERROR_LINE_PATTERN.matcher(message);
        if (!matcher.find()) {
            return "未知";
        }
        return matcher.group(1);
    }

    private String recoverItems(String xml) {
        String items = collectItems(xml);
        if (items == null) {
            return null;
        }
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?><rss" + rssAttributes(xml) + "><channel>"
                + items + "</channel></rss>";
    }

    private List<RssFeedEntry> readItemsOneByOne(String xml) {
        List<RssFeedEntry> entries = new ArrayList<RssFeedEntry>();
        Matcher items = ITEM_PATTERN.matcher(xml);
        String attributes = rssAttributes(xml);
        while (items.find()) {
            String one = "<?xml version=\"1.0\" encoding=\"UTF-8\"?><rss" + attributes + "><channel><item>"
                    + items.group(1) + "</item></channel></rss>";
            try {
                entries.addAll(readFeed(one));
            }
            catch (Exception ex) {
                log.info("跳过无法解析的RSS条目：{}", ex.getMessage());
            }
        }
        return entries;
    }

    private String collectItems(String xml) {
        Matcher items = ITEM_PATTERN.matcher(xml);
        StringBuilder body = new StringBuilder();
        int count = 0;
        while (items.find()) {
            body.append("<item>").append(items.group(1)).append("</item>");
            count++;
        }
        if (count == 0) {
            return null;
        }
        return body.toString();
    }

    private String rssAttributes(String xml) {
        Matcher root = RSS_OPEN_PATTERN.matcher(xml);
        if (!root.find() || root.group(1) == null) {
            return " version=\"2.0\"";
        }
        return root.group(1);
    }

    /**
     * 标题里的 AT&amp;T 这类裸 &amp; 会让整份 RSS 无法解析。CDATA 内的原文保持不动。
     */
    private String repairAmpersands(String xml) {
        if (xml == null || xml.isEmpty()) {
            return xml;
        }
        StringBuilder builder = new StringBuilder(xml.length());
        boolean cdata = false;
        int replaced = 0;
        int i = 0;
        while (i < xml.length()) {
            if (!cdata && xml.startsWith("<![CDATA[", i)) {
                cdata = true;
                builder.append("<![CDATA[");
                i += "<![CDATA[".length();
                continue;
            }
            if (cdata && xml.startsWith("]]>", i)) {
                cdata = false;
                builder.append("]]>");
                i += "]]>".length();
                continue;
            }
            char current = xml.charAt(i);
            if (!cdata && current == '&' && !entityReference(xml, i)) {
                builder.append("&amp;");
                replaced++;
                i++;
                continue;
            }
            builder.append(current);
            i++;
        }
        if (replaced > 0) {
            log.info("RSS正文含有{}个未转义的&，已转义后再解析", Integer.valueOf(replaced));
        }
        return builder.toString();
    }

    private boolean entityReference(String xml, int amp) {
        int end = xml.indexOf(';', amp + 1);
        if (end < 0 || end - amp > 16) {
            return false;
        }
        String body = xml.substring(amp + 1, end);
        if (body.isEmpty()) {
            return false;
        }
        if (body.charAt(0) == '#') {
            int start = 1;
            if (body.length() > 1 && (body.charAt(1) == 'x' || body.charAt(1) == 'X')) {
                start = 2;
            }
            if (start >= body.length()) {
                return false;
            }
            for (int i = start; i < body.length(); i++) {
                char current = body.charAt(i);
                boolean hex = start == 2 && ((current >= 'a' && current <= 'f') || (current >= 'A' && current <= 'F'));
                if ((current < '0' || current > '9') && !hex) {
                    return false;
                }
            }
            return true;
        }
        for (int i = 0; i < body.length(); i++) {
            char current = body.charAt(i);
            boolean letter = (current >= 'A' && current <= 'Z') || (current >= 'a' && current <= 'z');
            boolean digit = current >= '0' && current <= '9';
            if (i == 0 && !letter) {
                return false;
            }
            if (i > 0 && !letter && !digit) {
                return false;
            }
        }
        return true;
    }

    /**
     * 部分站点会在 CDATA 中混入 XML 1.0 禁止的控制字符，例如 36氪源里的 0x1E。先去掉再解析。
     */
    private String sanitizeXml(String xml) {
        if (xml == null || xml.isEmpty()) {
            return xml;
        }
        int start = xml.charAt(0) == '\uFEFF' ? 1 : 0;
        StringBuilder builder = new StringBuilder(xml.length() - start);
        int removed = 0;
        for (int i = start; i < xml.length(); i++) {
            char current = xml.charAt(i);
            if (isLegalXmlChar(current)) {
                builder.append(current);
                continue;
            }
            if (Character.isHighSurrogate(current) && i + 1 < xml.length() && Character.isLowSurrogate(xml.charAt(i + 1))) {
                builder.append(current);
                builder.append(xml.charAt(++i));
                continue;
            }
            removed++;
        }
        if (removed > 0) {
            log.info("RSS正文含有{}个XML非法字符，已跳过后再解析", removed);
        }
        return builder.toString();
    }

    private boolean isLegalXmlChar(char current) {
        return current == 0x9 || current == 0xA || current == 0xD
                || (current >= 0x20 && current <= 0xD7FF)
                || (current >= 0xE000 && current <= 0xFFFD);
    }

    private Charset detectCharset(byte[] body, String contentType) {
        if (body.length >= 3 && (body[0] & 0xFF) == 0xEF && (body[1] & 0xFF) == 0xBB && (body[2] & 0xFF) == 0xBF) {
            return StandardCharsets.UTF_8;
        }
        int probeLength = Math.min(body.length, 300);
        String head = new String(body, 0, probeLength, StandardCharsets.ISO_8859_1);
        Matcher encodingMatcher = ENCODING_PATTERN.matcher(head);
        if (encodingMatcher.find()) {
            Charset declared = charsetOrNull(encodingMatcher.group(1));
            if (declared != null) {
                return declared;
            }
        }
        if (contentType != null) {
            Matcher charsetMatcher = CHARSET_PATTERN.matcher(contentType);
            if (charsetMatcher.find()) {
                Charset headerCharset = charsetOrNull(charsetMatcher.group(1));
                if (headerCharset != null) {
                    return headerCharset;
                }
            }
        }
        return StandardCharsets.UTF_8;
    }

    private Charset charsetOrNull(String name) {
        try {
            return Charset.forName(name.trim());
        }
        catch (Exception ex) {
            return null;
        }
    }

    private byte[] readLimited(InputStream inputStream) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int total = 0;
        int read;
        while ((read = inputStream.read(buffer)) != -1) {
            total += read;
            if (total > MAX_BYTES) {
                throw new IOException("RSS响应超过2MB");
            }
            output.write(buffer, 0, read);
        }
        return output.toByteArray();
    }
}
