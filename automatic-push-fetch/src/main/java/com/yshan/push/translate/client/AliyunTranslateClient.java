package com.yshan.push.translate.client;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yshan.push.enums.TranslatorTypeEnum;
import com.yshan.push.translate.entity.TranslateConfig;
import com.yshan.push.translate.service.TranslateService;
import com.yshan.push.translate.support.AliyunRpcSigner;
import com.yshan.push.utils.PushUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

/**
 * 阿里云机器翻译 GetBatchTranslate（alimt 2018-10-12）。
 * 一次 HTTP 提交文本数组，按 index 对齐。AccessKeyId 用 clientId，AccessKeySecret 用 clientSecret。
 * 请求地址默认 {@code https://mt.cn-hangzhou.aliyuncs.com/}，建议 is_proxy=0，正文是表单而不是 JSON。
 * 官方批量接口单条约 1000 字、一次最多 50 条。
 */
@Slf4j
@Component
public class AliyunTranslateClient extends TranslateService {

    private static final String DEFAULT_URL = "https://mt.cn-hangzhou.aliyuncs.com/";
    private static final int BATCH_ITEMS = 50;
    private static final int CHAR_BUDGET = 8000;
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'")
            .withZone(ZoneOffset.UTC);
    private final ThreadLocal<Integer> batchExpect = new ThreadLocal<Integer>();

    @Override
    public TranslatorTypeEnum translatorType() {
        return TranslatorTypeEnum.ALIYUN;
    }

    @Override
    protected boolean alignByOrder() {
        return true;
    }

    @Override
    protected int maxBatchItems() {
        return BATCH_ITEMS;
    }

    @Override
    protected int maxBatchChars() {
        return CHAR_BUDGET;
    }

    @Override
    protected String requestUrl(TranslateConfig translateConfig) {
        String url = PushUtils.trimToNull(translateConfig.getRequestUrl());
        return url == null ? DEFAULT_URL : url;
    }

    @Override
    protected HttpHeaders buildHeaders(TranslateConfig translateConfig) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/x-www-form-urlencoded;charset=UTF-8"));
        headers.set("Accept", "application/json");
        return headers;
    }

    @Override
    protected JSONObject buildRequestBody(TranslateConfig translateConfig, String text, String targetLang,
                                          boolean multiple) {
        List<String> sources = sourceLines(text, multiple);
        batchExpect.set(Integer.valueOf(sources.size()));
        Map<String, String> ordered = new LinkedHashMap<String, String>();
        for (int i = 0; i < sources.size(); i++) {
            ordered.put(String.valueOf(i), sources.get(i));
        }
        Map<String, String> params = new TreeMap<String, String>();
        params.put("Format", "JSON");
        params.put("Version", "2018-10-12");
        params.put("AccessKeyId", translateConfig.getClientId() == null ? "" : translateConfig.getClientId());
        params.put("SignatureMethod", "HMAC-SHA1");
        params.put("Timestamp", TIMESTAMP.format(Instant.now()));
        params.put("SignatureVersion", "1.0");
        params.put("SignatureNonce", UUID.randomUUID().toString());
        params.put("Action", "GetBatchTranslate");
        params.put("FormatType", "text");
        params.put("SourceLanguage", "auto");
        params.put("TargetLanguage", "zh");
        params.put("Scene", "general");
        params.put("ApiType", "translate_standard");
        params.put("SourceText", JSON.toJSONString(ordered));
        String secret = PushUtils.trimToNull(translateConfig.getClientSecret());
        params.put("Signature", AliyunRpcSigner.sign(params, secret == null ? "" : secret));
        JSONObject body = new JSONObject();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            body.put(entry.getKey(), entry.getValue());
        }
        return body;
    }

    @Override
    protected JSONObject parseResponse(boolean multiple, ResponseEntity<String> response) {
        Integer expected = batchExpect.get();
        batchExpect.remove();
        if (response == null || response.getBody() == null) {
            return null;
        }
        JSONObject root = JSONObject.parseObject(response.getBody());
        if (root == null || !codeOk(root.get("Code"))) {
            log.info("阿里云翻译失败，Code={}", root == null ? null : root.get("Code"));
            return null;
        }
        JSONArray list = root.getJSONArray("TranslatedList");
        if (list == null || list.isEmpty()) {
            log.info("阿里云翻译结果缺少 TranslatedList");
            return null;
        }
        int expect = expected == null ? list.size() : expected.intValue();
        String[] texts = new String[Math.max(expect, 0)];
        for (int i = 0; i < texts.length; i++) {
            texts[i] = "";
        }
        for (int i = 0; i < list.size(); i++) {
            JSONObject item = list.getJSONObject(i);
            if (item == null) {
                continue;
            }
            int index = readIndex(item.get("index"), -1);
            if (index < 0 || index >= texts.length) {
                continue;
            }
            if (!codeOk(item.get("code"))) {
                continue;
            }
            String translated = item.getString("translated");
            texts[index] = translated == null ? "" : translated;
        }
        JSONObject result = new JSONObject();
        if (!multiple) {
            result.put("data", texts.length == 0 ? null : texts[0]);
            return result;
        }
        JSONArray array = new JSONArray();
        for (int i = 0; i < texts.length; i++) {
            array.add(texts[i]);
        }
        result.put("data", array.toJSONString());
        return result;
    }

    @Override
    protected boolean quotaExhausted(int status, String body) {
        JSONObject json = readJson(body);
        if (json == null || json.get("Code") == null) {
            return false;
        }
        String code = String.valueOf(json.get("Code"));
        if ("200".equals(code)) {
            return false;
        }
        if ("10013".equals(code)) {
            return true;
        }
        String message = json.getString("Message");
        if (message == null) {
            return false;
        }
        return message.contains("欠费") || message.contains("余额")
                || message.contains("Quota") || message.contains("InsufficientBalance");
    }

    @Override
    protected boolean vendorRetryable(String body) {
        JSONObject json = readJson(body);
        if (json == null || json.get("Code") == null) {
            return false;
        }
        String code = String.valueOf(json.get("Code"));
        return "10001".equals(code) || "10002".equals(code);
    }

    private JSONObject readJson(String body) {
        if (body == null || !body.trim().startsWith("{")) {
            return null;
        }
        try {
            return JSONObject.parseObject(body.trim());
        } catch (Exception ex) {
            log.info("解析阿里云响应失败", ex);
            return null;
        }
    }

    private boolean codeOk(Object code) {
        return code != null && "200".equals(String.valueOf(code));
    }

    private int readIndex(Object raw, int fallback) {
        if (raw == null) {
            return fallback;
        }
        try {
            return Integer.parseInt(String.valueOf(raw).trim());
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }

    private List<String> sourceLines(String text, boolean multiple) {
        List<String> lines = new ArrayList<String>();
        if (!multiple) {
            lines.add(text == null ? "" : text);
            return lines;
        }
        JSONArray array = JSONArray.parseArray(text);
        if (array == null) {
            lines.add(text == null ? "" : text);
            return lines;
        }
        for (int i = 0; i < array.size(); i++) {
            String line = array.getString(i);
            lines.add(line == null ? "" : line);
        }
        return lines;
    }
}
