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
 * DeepL 翻译。text 为字符串数组，translations 与发送顺序一一对应。
 */
@Slf4j
@Component
public class DeeplTranslateClient extends TranslateService {

    /** DeepL 单次最多 50 条文本。 */
    private static final int BATCH_ITEMS = 50;
    /** 请求体上限 128KiB，单批正文字数留出余量。 */
    private static final int CHAR_BUDGET = 60000;
    /** DeepL 简体中文语言码。 */
    private static final String TARGET_LANG = "ZH-HANS";

    @Override
    public TranslatorTypeEnum translatorType() {
        return TranslatorTypeEnum.DEEPL;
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
    protected HttpHeaders buildHeaders(TranslateConfig translateConfig) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add("Authorization", "DeepL-Auth-Key " + translateConfig.getApiKey());
        return headers;
    }

    @Override
    protected JSONObject buildRequestBody(TranslateConfig translateConfig, String text,
                                          String targetLang, boolean multiple) {
        JSONArray texts = multiple ? JSONArray.parseArray(text) : new JSONArray();
        if (!multiple) {
            texts.add(text);
        }
        JSONObject body = new JSONObject();
        body.put("text", texts);
        body.put("target_lang", TARGET_LANG);
        return body;
    }

    @Override
    protected JSONObject parseResponse(boolean multiple, ResponseEntity<String> response) {
        if (response == null || response.getBody() == null) {
            return null;
        }
        JSONObject deeplJson = JSONObject.parseObject(response.getBody());
        JSONArray translations = deeplJson == null ? null : deeplJson.getJSONArray("translations");
        if (translations == null || translations.isEmpty()) {
            log.info("DeepL 翻译结果缺少 translations");
            return null;
        }
        JSONObject result = new JSONObject();
        if (!multiple) {
            JSONObject first = translations.getJSONObject(0);
            result.put("data", first == null ? null : first.getString("text"));
            return result;
        }
        JSONArray texts = new JSONArray();
        for (int i = 0; i < translations.size(); i++) {
            JSONObject item = translations.getJSONObject(i);
            texts.add(item == null ? "" : PushUtils.trimToNull(item.getString("text")));
        }
        result.put("data", texts.toJSONString());
        return result;
    }

    @Override
    protected boolean quotaExhausted(int status, String body) {
        if (status == 456) {
            return true;
        }
        if (status == 200 || body == null) {
            return false;
        }
        return body.contains("Quota exceeded");
    }
}
