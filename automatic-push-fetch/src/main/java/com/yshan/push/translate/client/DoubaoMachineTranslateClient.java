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
 * 豆包语音机器翻译大模型。
 * POST {@code https://openspeech.bytedance.com/api/v3/machine_translation/matx_translate}。
 * {@code text_list} 与 {@code translation_list} 按下标对齐，单次最多 16 条。
 * 配了 {@code client_id} 时走旧版控制台的 AppKey + AccessKey，否则用 {@code X-Api-Key}。
 * {@code quota_unit=token} 时按每条 {@code usage.total_tokens} 累加。
 */
@Slf4j
@Component
public class DoubaoMachineTranslateClient extends TranslateService {

    private static final String DEFAULT_URL = "https://openspeech.bytedance.com/api/v3/machine_translation/matx_translate";
    private static final String RESOURCE_ID = "volc.speech.mt";
    private static final int SUCCESS_CODE = 20000000;
    /** 服务内部错误，HTTP 200 时仍按原有间隔重试。 */
    private static final int RETRYABLE_CODE = 55000001;
    /** 文档限制：text_list 不超过 16 条。 */
    private static final int BATCH_ITEMS = 16;
    private static final int CHAR_BUDGET = 8000;

    @Override
    public TranslatorTypeEnum translatorType() {
        return TranslatorTypeEnum.DOUBAO_MACHINE;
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
        headers.add("X-Api-Resource-Id", RESOURCE_ID);
        headers.add("X-Api-Request-Id", UUID.randomUUID().toString());
        String appId = PushUtils.trimToNull(translateConfig.getClientId());
        String accessKey = PushUtils.firstNonBlank(translateConfig.getClientSecret(), translateConfig.getApiKey());
        if (appId != null && accessKey != null) {
            headers.add("X-Api-App-Key", appId);
            headers.add("X-Api-Access-Key", accessKey);
            return headers;
        }
        headers.add("X-Api-Key", translateConfig.getApiKey());
        return headers;
    }

    @Override
    protected JSONObject buildRequestBody(TranslateConfig translateConfig, String text, String targetLang,
                                          boolean multiple) {
        JSONArray textList = multiple ? JSONArray.parseArray(text) : new JSONArray();
        if (!multiple) {
            textList.add(text);
        }
        JSONObject body = new JSONObject();
        body.put("target_language", "zh");
        body.put("text_list", textList);
        return body;
    }

    @Override
    protected JSONObject parseResponse(boolean multiple, ResponseEntity<String> response) {
        if (response == null || response.getBody() == null) {
            return null;
        }
        JSONObject root = JSONObject.parseObject(response.getBody());
        if (root == null || root.getIntValue("code") != SUCCESS_CODE) {
            log.info("豆包机器翻译失败，code={}，{}",
                    root == null ? null : root.getInteger("code"),
                    root == null ? null : root.getString("message"));
            return null;
        }
        JSONObject data = root.getJSONObject("data");
        JSONArray list = data == null ? null : data.getJSONArray("translation_list");
        if (list == null || list.isEmpty()) {
            log.info("豆包机器翻译结果缺少 translation_list");
            return null;
        }
        JSONObject result = new JSONObject();
        if (!multiple) {
            JSONObject first = list.getJSONObject(0);
            result.put("data", first == null ? null : first.getString("translation"));
            return result;
        }
        JSONArray texts = new JSONArray();
        for (int i = 0; i < list.size(); i++) {
            JSONObject item = list.getJSONObject(i);
            String translated = item == null ? null : PushUtils.trimToNull(item.getString("translation"));
            texts.add(translated == null ? "" : translated);
        }
        result.put("data", texts.toJSONString());
        return result;
    }

    @Override
    protected boolean quotaExhausted(int status, String body) {
        if (body == null || body.contains("\"translation_list\"")) {
            return false;
        }
        String lower = body.toLowerCase();
        return body.contains("额度") || body.contains("欠费") || body.contains("余额不足")
                || lower.contains("quota") || lower.contains("insufficient");
    }

    @Override
    protected boolean vendorRetryable(String body) {
        Integer code = businessCode(body);
        return code != null && code.intValue() == RETRYABLE_CODE;
    }

    private Integer businessCode(String body) {
        if (body == null || !body.contains("\"code\"")) {
            return null;
        }
        try {
            JSONObject json = JSONObject.parseObject(body.trim());
            return json == null ? null : json.getInteger("code");
        } catch (Exception ex) {
            log.info("解析豆包机器翻译状态码失败", ex);
            return null;
        }
    }
}
