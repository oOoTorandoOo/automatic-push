package com.yshan.push.http;

import com.alibaba.fastjson.JSONObject;
import com.yshan.common.core.constant.SecurityConstants;
import com.yshan.external.feign.RemoteHttpService;
import com.yshan.external.param.HttpParam;
import com.yshan.push.utils.PushUtils;
import feign.FeignException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;

/**
 * 通过 RemoteHttpService 访问外网。请求头和 JSON 正文放进 HttpParam，查询参数拼在 url 上。
 * Feign 方法直接返回 ResponseEntity，不再包一层 R。
 */
@Slf4j
@Component
public class RemoteHttpGateway {

    private static final int DETAIL_LIMIT = 300;

    @Autowired
    private RemoteHttpService remoteHttpService;

    /**
     * 调用外网 GET。查询参数要先写进 url。
     *
     * @param url 完整地址，可以带已编码的查询串
     * @param headers 请求头，为空时不附加
     * @return 上游状态码、正文和响应头
     */
    public ResponseEntity<String> get(String url, HttpHeaders headers) {
        return exchange(false, url, headers, null);
    }

    /**
     * 调用外网 POST。body 为 null 或空对象时不发送 JSON 正文。
     *
     * @param url 完整地址
     * @param headers 请求头，为空时不附加
     * @param body JSON 正文
     * @return 上游状态码、正文和响应头
     */
    public ResponseEntity<String> post(String url, HttpHeaders headers, JSONObject body) {
        return exchange(true, url, headers, body, true);
    }

    /**
     * POST 并返回上游状态码和正文。4xx、5xx 不抛出，调用方自行读取错误信息。
     * 地址为空或网络失败时仍抛出。
     *
     * @param url 完整地址
     * @param headers 请求头
     * @param body JSON 正文
     * @return 上游响应
     */
    public ResponseEntity<String> postResponse(String url, HttpHeaders headers, JSONObject body) {
        return exchange(true, url, headers, body, false);
    }

    /**
     * 调用外网 GET，非 2xx 时抛出带状态码的异常。
     *
     * @param url 完整地址
     * @param headers 请求头
     * @param action 失败说明，不要包含密钥
     * @return 响应正文，空响应返回空串
     */
    public String getText(String url, HttpHeaders headers, String action) {
        ResponseEntity<String> response = get(url, headers);
        int status = response.getStatusCodeValue();
        if (status < 200 || status >= 300) {
            throw new IllegalStateException(action + "，HTTP " + status + safeDetail(response.getBody()));
        }
        return response.getBody() == null ? "" : response.getBody();
    }

    private ResponseEntity<String> exchange(boolean post, String url, HttpHeaders headers, JSONObject body) {
        return exchange(post, url, headers, body, true);
    }

    private ResponseEntity<String> exchange(boolean post, String url, HttpHeaders headers, JSONObject body,
                                            boolean failOnHttpError) {
        if (url == null || url.trim().isEmpty()) {
            throw new IllegalStateException("外网HTTP调用失败，地址为空");
        }
        HttpParam param = new HttpParam();
        param.setUrl(url);
        param.setHeaders(headers == null ? new HttpHeaders() : headers);
        if (post && body != null && !body.isEmpty()) {
            param.setBody(body);
        }
        try {
            log.info("外网HTTP调用：{}，请求头：{}，请求体：{}", url, maskHeaders(param.getHeaders()), param.getBody());
            ResponseEntity<String> response = post
                    ? remoteHttpService.exchangePost(param, SecurityConstants.FROM_IN)
                    : remoteHttpService.exchangeGet(param, SecurityConstants.FROM_IN);
            log.info("外网HTTP调用返回：{}，响应头：{}，响应体：{}", response.getStatusCodeValue(), response.getHeaders(), response.getBody());
            if (response == null) {
                throw new IllegalStateException("外网HTTP调用失败，未返回响应体");
            }
            return response;
        }
        catch (FeignException ex) {
            if (ex.status() == HttpStatus.NOT_MODIFIED.value()) {
                return new ResponseEntity<String>("", copyHeaders(ex.responseHeaders()), HttpStatus.NOT_MODIFIED);
            }
            if (!failOnHttpError && ex.status() > 0) {
                String raw = ex.contentUTF8();
                return ResponseEntity.status(ex.status())
                        .headers(copyHeaders(ex.responseHeaders()))
                        .body(raw == null ? "" : raw);
            }
            String status = ex.status() > 0 ? "，HTTP " + ex.status() : "";
            throw new IllegalStateException("外网HTTP调用失败" + status + safeDetail(ex.contentUTF8()), ex);
        }
        catch (IllegalStateException ex) {
            throw ex;
        }
        catch (RuntimeException ex) {
            throw new IllegalStateException("外网HTTP调用失败：" + PushUtils.safeText(ex.getMessage()), ex);
        }
    }

    private HttpHeaders copyHeaders(Map<String, Collection<String>> source) {
        HttpHeaders headers = new HttpHeaders();
        if (source == null) {
            return headers;
        }
        for (Map.Entry<String, Collection<String>> entry : source.entrySet()) {
            if (entry.getKey() == null || entry.getValue() == null) {
                continue;
            }
            headers.addAll(entry.getKey(), new ArrayList<String>(entry.getValue()));
        }
        return headers;
    }

    private HttpHeaders maskHeaders(HttpHeaders headers) {
        HttpHeaders masked = new HttpHeaders();
        if (headers == null) {
            return masked;
        }
        masked.putAll(headers);
        for (String name : new ArrayList<String>(masked.keySet())) {
            if (name != null && (name.equalsIgnoreCase("authorization")
                    || name.equalsIgnoreCase("x-api-key")
                    || name.equalsIgnoreCase("x-goog-api-key")
                    || name.equalsIgnoreCase("apikey"))) {
                masked.set(name, "***");
            }
        }
        return masked;
    }

    private String safeDetail(String body) {
        if (body == null) {
            return "";
        }
        String trimmed = body.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        if (trimmed.length() > DETAIL_LIMIT) {
            trimmed = trimmed.substring(0, DETAIL_LIMIT);
        }
        trimmed = PushUtils.safeText(trimmed);
        trimmed = trimmed.replaceAll("(?i)(ApiKey|Authorization)\\s*[:=]\\s*\\S+", "$1=***");
        return "，" + trimmed;
    }
}
