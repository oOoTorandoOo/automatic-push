package com.yshan.push.assets.fetch.api;

import com.alibaba.fastjson.JSONObject;
import com.yshan.push.assets.entity.ContentSource;
import com.yshan.push.enums.ContentTypeEnum;
import com.yshan.push.enums.ProviderTypeEnum;
import com.yshan.push.assets.fetch.ContentProviderSerivce;
import com.yshan.push.assets.fetch.FetchSnapshot;
import com.yshan.push.assets.fetch.FetchedItem;
import com.yshan.push.assets.fetch.rss.FetchCursor;
import com.yshan.push.http.SourceHttpProxy;
import com.yshan.push.assets.fetch.rss.RssFeedClient;
import com.yshan.push.assets.fetch.rss.RssFeedEntry;
import com.yshan.push.assets.fetch.rss.RssFeedSnapshot;
import com.yshan.push.utils.PushUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Medium 公开标签订阅。只拉 medium.com 自己的 RSS，不走镜像或付费全文。
 * query=monetize 对应 https://medium.com/feed/tag/monetize
 * source_config 示例：{"query":"monetize","limit":10}
 * proxy 可选，只有 source_config 里显式填写时才用于这一次 Medium 请求，例如 {"proxy":"http://127.0.0.1:7890"}。
 * 系统 VPN 已经接管流量时不要再填 proxy。显式代理失败后不设置代理再直连一次。
 * 未填 proxy 且直连超时（浏览器能开、Java 不走系统代理）时，先用本机系统代理重试，仍不通再走 RemoteHttpService。
 * is_proxy 为 1 时改为 RemoteHttpService，不再使用 source_config.proxy，也不再本机直连重试。
 * 如果 source_url 本身是 medium.com 的 RSS，则优先使用它。
 * 这一次 HTTPS 只启用 TLSv1.2，仍校验证书，不改 JVM 全局协议或代理属性。
 */
@Slf4j
@Component
public class MediumContentProvider extends ContentProviderSerivce {

    private static final String TAG_FEED_URL = "https://medium.com/feed/tag/";
    private static final String USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36";
    private static final String ACCEPT = "application/rss+xml, application/xml, text/xml, */*";
    private static final String ACCEPT_LANGUAGE = "zh-CN,zh;q=0.9,en-US;q=0.8,en;q=0.7";
    private static final int DEFAULT_LIMIT = 10;
    private static final int MAX_LIMIT = 10;
    private static final int CONNECT_TIMEOUT_MS = 30_000;
    private static final int READ_TIMEOUT_MS = 30_000;
    private static final int PROXY_LOOKUP_MS = 2_000;
    private static final Pattern PROXY_ENABLE = Pattern.compile("(?m)^\\s*(HTTPS|SOCKS)Enable\\s*:\\s*(\\d+)");
    private static final Pattern PROXY_HOST = Pattern.compile("(?m)^\\s*(HTTPS|SOCKS)Proxy\\s*:\\s*(\\S+)");
    private static final Pattern PROXY_PORT = Pattern.compile("(?m)^\\s*(HTTPS|SOCKS)Port\\s*:\\s*(\\d+)");

    @Autowired
    private RssFeedClient rssFeedClient;

    @Override
    public ProviderTypeEnum providerType() {
        return ProviderTypeEnum.PROVIDER_MEDIUM;
    }

    @Override
    public FetchSnapshot fetch(ContentSource source) {
        JSONObject config = readConfig(source);
        String query = PushUtils.trimToNull(config.getString("query"));
        int limit = PushUtils.intValue(config, "limit", DEFAULT_LIMIT);
        if (limit < 1) {
            limit = 1;
        }
        limit = Math.min(limit, MAX_LIMIT);
        String feedUrl = feedUrl(source, query);
        boolean remote = SourceHttpProxy.enabled(source.getIsProxy());
        ProxyChoice proxy = remote ? null : resolveProxy(config);
        if (proxy != null) {
            log.info("Medium订阅源使用出站代理，源id={}，来源={}，代理={}:{}", source.getId(), proxy.source, proxy.host, proxy.port);
        }
        if (remote) {
            log.info("Medium订阅源走外网HTTP，源id={}", source.getId());
        }

        RssFeedSnapshot snapshot = loadFeed(source, feedUrl, proxy, remote);
        String cursor = FetchCursor.parse(source.getFetchCursor()).merge(snapshot.getEtag(), snapshot.getLastModified()).format();
        if (snapshot.isNotModified()) {
            return FetchSnapshot.notModified(cursor, ContentTypeEnum.HTML.name());
        }
        List<RssFeedEntry> rawEntries = snapshot.getEntries();
        if (rawEntries == null || rawEntries.isEmpty()) {
            log.info("Medium订阅源无结果，源id={}，url={}", source.getId(), feedUrl);
            return FetchSnapshot.ok(new ArrayList<FetchedItem>(), cursor, ContentTypeEnum.HTML.name());
        }
//        int size = Math.min(limit, rawEntries.size());
        List<FetchedItem> entries = new ArrayList<>();
        for (int i = 0; i < rawEntries.size(); i++) {
            FetchedItem item = toItem(rawEntries.get(i));
            if (item != null) {
                entries.add(item);
            }
        }
        /**
         * 拉取的数据是从上到下获取的，也就是最新的文章排在了最下面
         * 所以要list重新排序一下
         */
//        Collections.reverse(entries); //保存的时候再统一处理

        log.info("Medium订阅源拉取完成，源id={}，url={}，有效{}条", source.getId(), feedUrl, entries.size());
        return FetchSnapshot.ok(entries, cursor, ContentTypeEnum.RSS.name());
    }

    private String feedUrl(ContentSource source, String query) {
        String configured = PushUtils.trimToNull(source.getSourceUrl());
        if (configured != null && isPublicMediumFeed(configured)) {
            return configured;
        }
        if (query == null) {
            throw new IllegalStateException("Medium内容源缺少source_config.query，或把 medium.com 公开RSS填到source_url");
        }
        String tag = query.trim().toLowerCase().replace(' ', '-').replaceAll("[^a-z0-9-]", "");
        tag = tag.replaceAll("-{2,}", "-").replaceAll("^-|-$", "");
        if (tag.isEmpty()) {
            throw new IllegalStateException("Medium搜索词无法对应公开标签：" + query);
        }
        return TAG_FEED_URL + tag;
    }

    /**
     * 只接受 https://medium.com 或 *.medium.com 上的 /feed。镜像站和文章页不在此列。
     */
    private boolean isPublicMediumFeed(String raw) {
        URI uri;
        try {
            uri = new URI(raw);
        }
        catch (URISyntaxException ex) {
            return false;
        }
        if (uri.getScheme() == null || !"https".equalsIgnoreCase(uri.getScheme())) {
            return false;
        }
        String host = uri.getHost();
        if (host == null) {
            return false;
        }
        host = host.toLowerCase();
        if (!"medium.com".equals(host) && !host.endsWith(".medium.com")) {
            return false;
        }
        String path = uri.getPath() == null ? "" : uri.getPath();
        if (path.length() > 1 && path.endsWith("/")) {
            path = path.substring(0, path.length() - 1);
        }
        return "/feed".equals(path) || path.startsWith("/feed/") || path.endsWith("/feed");
    }

    private FetchedItem toItem(RssFeedEntry raw) {
        if (raw == null || PushUtils.trimToNull(raw.getTitle()) == null || PushUtils.trimToNull(raw.getLink()) == null) {
            return null;
        }
        FetchedItem item = new FetchedItem();
        String guid = PushUtils.trimToNull(raw.getGuid());
        item.setGuid(guid == null ? raw.getLink() : (guid.startsWith("medium:") ? guid : "medium:" + guid));
        item.setLink(raw.getLink());
        item.setTitle(raw.getTitle());
        item.setSummary(raw.getSummary());
        item.setContent(PushUtils.trimToNull(raw.getSummary()) != null ? raw.getSummary() : raw.getContent());
        item.setAuthor(raw.getAuthor());
        item.setLanguage(raw.getLanguage());
        item.setTags(raw.getTags());
        item.setOrginl(raw.getContent());
        item.setPublishedTime(raw.getPublishedTime());
        return item;
    }

    private RssFeedSnapshot loadFeed(ContentSource source, String feedUrl, ProxyChoice proxy, boolean remote) {
        Map<String, String> headers = browserHeaders();
        if (remote) {
            return requestFeed(feedUrl, source.getFetchCursor(), null, headers, true);
        }
        Proxy explicitProxy = proxy == null ? null : proxy.proxy;
        try {
            return requestFeed(feedUrl, source.getFetchCursor(), explicitProxy, headers, false);
        } catch (IllegalStateException ex) {
            if (explicitProxy == null) {
                if (!connectivityFailure(ex)) {
                    log.info("Medium订阅源拉取失败，源id={}，地址={}，原因={}", source.getId(), feedUrl, PushUtils.failureDetail(ex));
                    throw singleFailed(feedUrl, ex);
                }
                return retryWhenUnreachable(source, feedUrl, headers, ex);
            }
            log.info("Medium订阅源经显式代理拉取失败，改为直连重试，源id={}，代理={}:{}，原因={}",
                    source.getId(), proxy.host, proxy.port, PushUtils.failureDetail(ex));
            try {
                return requestFeed(feedUrl, source.getFetchCursor(), null, headers, false);
            } catch (IllegalStateException directEx) {
                log.info("Medium订阅源直连重试失败，源id={}，地址={}，原因={}", source.getId(), feedUrl, PushUtils.failureDetail(directEx));
                throw bothFailed(feedUrl, ex, directEx);
            }
        }
    }

    /**
     * 直连超时后，先用系统里浏览器正在用的代理，再走外网 HTTP。
     *
     * @param source 内容源
     * @param feedUrl 订阅地址
     * @param headers 请求头
     * @param directFailure 直连失败
     * @return 拉取结果
     */
    private RssFeedSnapshot retryWhenUnreachable(ContentSource source, String feedUrl, Map<String, String> headers,
                                                 IllegalStateException directFailure) {
        ProxyChoice system = systemProxy();
        if (system != null) {
            log.info("Medium订阅源直连超时，改走系统代理，源id={}，代理={}:{}", source.getId(), system.host, Integer.valueOf(system.port));
            try {
                return requestFeed(feedUrl, source.getFetchCursor(), system.proxy, headers, false);
            }
            catch (IllegalStateException systemEx) {
                if (!connectivityFailure(systemEx)) {
                    log.info("Medium订阅源经系统代理拉取失败，源id={}，地址={}，原因={}", source.getId(), feedUrl, PushUtils.failureDetail(systemEx));
                    throw singleFailed(feedUrl, systemEx);
                }
                log.info("Medium订阅源经系统代理仍无法连接，源id={}，原因={}", source.getId(), PushUtils.failureDetail(systemEx));
            }
        }
        log.info("Medium订阅源改为外网HTTP重试，源id={}，地址={}", source.getId(), feedUrl);
        try {
            return requestFeed(feedUrl, source.getFetchCursor(), null, headers, true);
        }
        catch (IllegalStateException remoteEx) {
            throw new IllegalStateException("Medium订阅源拉取失败：" + PushUtils.failureDetail(remoteEx)
                    + "，地址=" + feedUrl
                    + "。直连失败（" + PushUtils.failureDetail(directFailure) + "）后已尝试系统代理和外网HTTP", remoteEx);
        }
    }

    private boolean connectivityFailure(Throwable error) {
        Throwable current = error;
        int depth = 0;
        while (current != null && depth < 8) {
            String message = current.getMessage() == null ? "" : current.getMessage().toLowerCase(Locale.US);
            if (message.contains("connect timed out")
                    || message.contains("connection timed out")
                    || message.contains("connect reset")
                    || message.contains("connection reset")
                    || message.contains("unexpected end of file")
                    || message.contains("network is unreachable")
                    || message.contains("no route to host")
                    || message.contains("connection refused")) {
                return true;
            }
            Throwable next = current.getCause();
            if (next == current) {
                break;
            }
            current = next;
            depth++;
        }
        return false;
    }

    /**
     * 读取 macOS 系统代理。浏览器走代理时 Java 直连不会自动使用它。
     *
     * @return 系统 HTTPS 或 SOCKS 代理，没有开启时返回 null
     */
    private ProxyChoice systemProxy() {
        String os = System.getProperty("os.name", "");
        if (os.toLowerCase(Locale.US).indexOf("mac") < 0) {
            return null;
        }
        Process process = null;
        try {
            process = new ProcessBuilder("scutil", "--proxy").redirectErrorStream(true).start();
            String text = readProcess(process);
            ProxyChoice https = proxyFromScutil(text, "HTTPS", Proxy.Type.HTTP);
            if (https != null) {
                return https;
            }
            return proxyFromScutil(text, "SOCKS", Proxy.Type.SOCKS);
        }
        catch (Exception ex) {
            log.info("读取系统代理失败：{}", ex.getMessage());
            return null;
        }
        finally {
            if (process != null && process.isAlive()) {
                process.destroy();
            }
        }
    }

    private String readProcess(Process process) throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        InputStream input = process.getInputStream();
        byte[] buffer = new byte[1024];
        long deadline = System.currentTimeMillis() + PROXY_LOOKUP_MS;
        while (System.currentTimeMillis() < deadline) {
            while (input.available() > 0) {
                int count = input.read(buffer);
                if (count < 0) {
                    break;
                }
                output.write(buffer, 0, count);
            }
            if (process.waitFor(200L, TimeUnit.MILLISECONDS)) {
                int count;
                while ((count = input.read(buffer)) > 0) {
                    output.write(buffer, 0, count);
                }
                break;
            }
        }
        return new String(output.toByteArray(), StandardCharsets.UTF_8);
    }

    private ProxyChoice proxyFromScutil(String text, String name, Proxy.Type type) {
        if (text == null || text.isEmpty()) {
            return null;
        }
        Matcher enable = PROXY_ENABLE.matcher(text);
        boolean opened = false;
        while (enable.find()) {
            if (name.equals(enable.group(1)) && "1".equals(enable.group(2))) {
                opened = true;
                break;
            }
        }
        if (!opened) {
            return null;
        }
        String host = null;
        Matcher hosts = PROXY_HOST.matcher(text);
        while (hosts.find()) {
            if (name.equals(hosts.group(1))) {
                host = PushUtils.trimToNull(hosts.group(2));
                break;
            }
        }
        Integer port = null;
        Matcher ports = PROXY_PORT.matcher(text);
        while (ports.find()) {
            if (name.equals(ports.group(1))) {
                port = Integer.valueOf(ports.group(2));
                break;
            }
        }
        if (host == null || port == null || port.intValue() < 1) {
            return null;
        }
        ProxyChoice choice = new ProxyChoice();
        choice.proxy = new Proxy(type, InetSocketAddress.createUnresolved(host, port.intValue()));
        choice.host = host;
        choice.port = port.intValue();
        choice.source = "system";
        return choice;
    }

    private RssFeedSnapshot requestFeed(String feedUrl, String fetchCursor, Proxy proxy, Map<String, String> headers,
                                        boolean remote) {
        return rssFeedClient.fetch(feedUrl, fetchCursor, USER_AGENT, proxy,
                CONNECT_TIMEOUT_MS, READ_TIMEOUT_MS, headers, true, remote);
    }

    private Map<String, String> browserHeaders() {
        Map<String, String> headers = new LinkedHashMap<String, String>();
        headers.put("Accept", ACCEPT);
        headers.put("Accept-Language", ACCEPT_LANGUAGE);
        headers.put("Accept-Encoding", "identity");
        return headers;
    }

    private IllegalStateException singleFailed(String feedUrl, IllegalStateException ex) {
        return new IllegalStateException("Medium订阅源拉取失败：" + PushUtils.failureDetail(ex) + "，地址=" + feedUrl, ex);
    }

    private IllegalStateException bothFailed(String feedUrl, IllegalStateException proxyEx, IllegalStateException directEx) {
        return new IllegalStateException("Medium订阅源拉取失败：" + PushUtils.failureDetail(directEx)
                + "，地址=" + feedUrl
                + "。显式代理失败（" + PushUtils.failureDetail(proxyEx) + "）后已直连重试，仍然失败。"
                + "系统 VPN 已接管流量时 source_config 不要填 proxy", directEx);
    }

    /**
     * 只使用 source_config.proxy。未填写时不设置 Proxy，请求走系统路由（包括已开启的 VPN）。
     */
    private ProxyChoice resolveProxy(JSONObject config) {
        String configured = PushUtils.trimToNull(config.getString("proxy"));
        if (configured == null) {
            return null;
        }
        return parseProxy(configured, "source_config");
    }

    private ProxyChoice parseProxy(String raw, String source) {
        String value = raw.trim();
        if (!value.contains("://")) {
            value = "http://" + value;
        }
        URI uri;
        try {
            uri = new URI(value);
        }
        catch (URISyntaxException ex) {
            throw new IllegalStateException("Medium订阅源 proxy 格式无效，示例 http://127.0.0.1:7890");
        }
        if (uri.getRawUserInfo() != null && !uri.getRawUserInfo().isEmpty()) {
            throw new IllegalStateException("Medium订阅源 proxy 请使用不带账号口令的地址，示例 http://127.0.0.1:7890");
        }
        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase();
        String host = PushUtils.trimToNull(uri.getHost());
        int port = uri.getPort();
        if (host == null || port < 1) {
            throw new IllegalStateException("Medium订阅源 proxy 格式无效，示例 http://127.0.0.1:7890");
        }
        Proxy.Type type;
        if ("http".equals(scheme) || "https".equals(scheme)) {
            type = Proxy.Type.HTTP;
        }
        else if ("socks".equals(scheme) || "socks4".equals(scheme) || "socks5".equals(scheme)) {
            type = Proxy.Type.SOCKS;
        }
        else {
            throw new IllegalStateException("Medium订阅源 proxy 仅支持 http 或 socks，示例 http://127.0.0.1:7890");
        }
        ProxyChoice choice = new ProxyChoice();
        choice.proxy = new Proxy(type, InetSocketAddress.createUnresolved(host, port));
        choice.host = host;
        choice.port = port;
        choice.source = source;
        return choice;
    }



//    private int intValue(JSONObject config, String key, int defaultValue) {
//        Integer value = config.getInteger(key);
//        return value == null ? defaultValue : value;
//    }
//
//    private String trimToNull(String value) {
//        if (value == null) {
//            return null;
//        }
//        String trimmed = value.trim();
//        return trimmed.isEmpty() ? null : trimmed;
//    }

    private static final class ProxyChoice {
        private Proxy proxy;
        private String host;
        private int port;
        private String source;
    }
}
