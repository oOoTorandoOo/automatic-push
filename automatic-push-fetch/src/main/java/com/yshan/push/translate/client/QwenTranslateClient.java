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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 通义千问，DashScope OpenAI 兼容对话接口。
 * 默认地址
 * {@code https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions}。
 * 多条文本走编号 JSON，不按条逐个调用。model 使用 aiModel，例如 qwen-turbo、qwen-plus。
 *
 * 千问翻译模型，api调用：
 * curl -X POST
 * https://llm-ykt1bgv3hum1ryie.cn-beijing.maas.aliyuncs.com/compatible-mode/v1/chat/completions
 * \
 * -H "Authorization: Bearer $DASHSCOPE_API_KEY" \
 * -H "Content-Type: application/json" \
 * -d '{
 * "model": "qwen-mt-flash",
 * "messages": [
 * {
 * "role": "user",
 * "content": "看完这个视频我没有笑"
 * }
 * ],
 * "translation_options": {
 * "source_lang": "auto",
 * "target_lang": "English"
 * }
 * }'
 *
 */
@Slf4j
@Component
public class QwenTranslateClient extends TranslateService {

    private static final String DEFAULT_URL = "https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions";

    /** 模型不支持一次请求多条。 */
    private static final int BATCH_ITEMS = 1;
    private static final int CHAR_BUDGET = 1000;


    @Override
    public TranslatorTypeEnum translatorType() {
        return TranslatorTypeEnum.QWEN;
    }

    @Override
    protected boolean supportsMerge() {
        return true;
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
        headers.add("Authorization", "Bearer " + translateConfig.getApiKey());
        return headers;
    }

    @Override
    protected JSONObject buildRequestBody(TranslateConfig translateConfig, String text, String targetLang,
            boolean multiple) {
        JSONArray messages = new JSONArray();
        // Map<String, String> systemMessage = new HashMap<String, String>();
        // systemMessage.put("role", "system");
        // systemMessage.put("content", systemPrompt(multiple));
        // messages.add(systemMessage);

        if (multiple) {
            JSONArray sources = JSONObject.parseObject(text).getJSONArray("items");
            if (sources != null && !sources.isEmpty()) {
                for (int i = 0; i < sources.size(); i++) {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("role", "user");
                    jsonObject.put("content", sources.getString(i));
                    messages.add(jsonObject);
                }
            }
        } else {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("role", "user");
            jsonObject.put("content", text);
            messages.add(jsonObject);
        }

        JSONObject body = new JSONObject();
        body.put("model", PushUtils.trimToNull(translateConfig.getAiModel()));
        body.put("messages", messages);
        JSONObject json = new JSONObject();
        json.put("source_lang", "auto");
        json.put("target_lang", targetLang);

        body.put("translation_options", json);
        return body;
    }

    @Override
    protected JSONObject parseResponse(boolean multiple, ResponseEntity<String> response) {
        return chatContent(response, "qwen");
    }

    private JSONObject chatContent(ResponseEntity<String> response, String name) {
//        if (response == null || response.getBody() == null) {
//            return null;
//        }
//        JSONObject root = JSONObject.parseObject(response.getBody());
//        JSONArray choices = root == null ? null : root.getJSONArray("choices");
//        return choices;
        return ZhipuTranslateClient.chatContent(response, name);
    }

}
