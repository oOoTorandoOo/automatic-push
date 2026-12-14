package com.yshan.push.translate.client;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yshan.push.enums.TranslatorTypeEnum;
import com.yshan.push.translate.entity.TranslateConfig;
import com.yshan.push.translate.service.TranslateService;
import com.yshan.push.utils.PushUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

/**
 * Google Cloud Translation API v2。q 为字符串数组，translations 与发送顺序一一对应。
 */
@Slf4j
@Component
public class GoogleTranslateClient extends TranslateService {

    /** v2 单次最多 128 条文本。 */
    private static final int BATCH_ITEMS = 128;
    private static final int CHAR_BUDGET = 30000;
    private static final String TARGET_LANG = "zh-CN";

    @Override
    public TranslatorTypeEnum translatorType() {
        return TranslatorTypeEnum.GOOGLE;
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
        String url = translateConfig.getRequestUrl();
        String apiKey = PushUtils.trimToNull(translateConfig.getApiKey());
        if (url == null || apiKey == null || url.contains("key=")) {
            return url;
        }
        return url + (url.contains("?") ? "&" : "?") + "key=" + PushUtils.encode(apiKey);
    }

    @Override
    protected HttpHeaders buildHeaders(TranslateConfig translateConfig) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    @Override
    protected JSONObject buildRequestBody(TranslateConfig translateConfig, String text,
                                          String targetLang, boolean multiple) {
        JSONArray queries = multiple ? JSONArray.parseArray(text) : new JSONArray();
        if (!multiple) {
            queries.add(text);
        }
        JSONObject body = new JSONObject();
        body.put("q", queries);
        body.put("target", TARGET_LANG);
        body.put("format", "text");
        return body;
    }

    @Override
    protected JSONObject parseResponse(boolean multiple, ResponseEntity<String> response) {
        if (response == null || response.getBody() == null) {
            return null;
        }
        JSONObject root = JSONObject.parseObject(response.getBody());
        JSONObject data = root == null ? null : root.getJSONObject("data");
        JSONArray translations = data == null ? null : data.getJSONArray("translations");
        if (translations == null || translations.isEmpty()) {
            log.info("Google 翻译结果缺少 translations");
            return null;
        }
        JSONObject result = new JSONObject();
        if (!multiple) {
            JSONObject first = translations.getJSONObject(0);
            result.put("data", first == null ? null : first.getString("translatedText"));
            return result;
        }
        JSONArray texts = new JSONArray();
        for (int i = 0; i < translations.size(); i++) {
            JSONObject item = translations.getJSONObject(i);
            String translated = item == null ? null : PushUtils.trimToNull(item.getString("translatedText"));
            texts.add(translated == null ? "" : translated);
        }
        result.put("data", texts.toJSONString());
        return result;
    }

    @Override
    protected boolean quotaExhausted(int status, String body) {
        if (status == 200 || body == null) {
            return false;
        }
        return body.contains("dailyLimitExceeded") || body.contains("monthlyLimitExceeded");
    }
}
