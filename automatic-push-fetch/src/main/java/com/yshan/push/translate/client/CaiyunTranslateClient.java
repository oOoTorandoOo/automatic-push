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

import java.util.UUID;

/**
 * 彩云小译。POST {@code https://api.interpreter.caiyunai.com/v1/translator}，
 * 请求头 {@code X-Authorization: token <apiKey>}。target 与 source 按下标对齐，单次最多 50 条。
 */
@Slf4j
@Component
public class CaiyunTranslateClient extends TranslateService {

    private static final String DEFAULT_URL = "https://api.interpreter.caiyunai.com/v1/translator";
    private static final int BATCH_ITEMS = 50;
    private static final int CHAR_BUDGET = 5000;

    @Override
    public TranslatorTypeEnum translatorType() {
        return TranslatorTypeEnum.CAIYUN;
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
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add("X-Authorization", "token " + translateConfig.getApiKey());
        return headers;
    }

    @Override
    protected JSONObject buildRequestBody(TranslateConfig translateConfig, String text, String targetLang,
                                          boolean multiple) {
        JSONArray source = multiple ? JSONArray.parseArray(text) : new JSONArray();
        if (!multiple) {
            source.add(text);
        }
        JSONObject body = new JSONObject();
        body.put("source", source);
        body.put("trans_type", "auto2zh");
        body.put("request_id", UUID.randomUUID().toString().replace("-", ""));
        body.put("detect", Boolean.TRUE);
        body.put("media", "text");
        return body;
    }

    @Override
    protected JSONObject parseResponse(boolean multiple, ResponseEntity<String> response) {
        if (response == null || response.getBody() == null) {
            return null;
        }
        JSONObject root = JSONObject.parseObject(response.getBody());
        JSONArray target = root == null ? null : root.getJSONArray("target");
        if (target == null || target.isEmpty()) {
            log.info("彩云翻译结果缺少 target");
            return null;
        }
        JSONObject result = new JSONObject();
        if (!multiple) {
            result.put("data", target.getString(0));
            return result;
        }
        JSONArray texts = new JSONArray();
        for (int i = 0; i < target.size(); i++) {
            String translated = PushUtils.trimToNull(target.getString(i));
            texts.add(translated == null ? "" : translated);
        }
        result.put("data", texts.toJSONString());
        return result;
    }

    @Override
    protected boolean quotaExhausted(int status, String body) {
        if (body == null || body.contains("\"target\"")) {
            return false;
        }
        return body.contains("额度") || body.toLowerCase().contains("quota");
    }
}
