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
 * 智谱 GLM 对话翻译。多条文本用编号 JSON 合并，按编号回写。
 */
@Slf4j
@Component
public class ZhipuTranslateClient extends TranslateService {

    @Override
    public TranslatorTypeEnum translatorType() {
        return TranslatorTypeEnum.ZHIPU;
    }

    @Override
    protected boolean supportsMerge() {
        return true;
    }

    @Override
    protected HttpHeaders buildHeaders(TranslateConfig translateConfig) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add("Authorization", "Bearer " + translateConfig.getApiKey());
        return headers;
    }

    @Override
    protected JSONObject buildRequestBody(TranslateConfig translateConfig, String text,
                                          String targetLang, boolean multiple) {
        List<Map<String, String>> messages = new ArrayList<Map<String, String>>();
        Map<String, String> systemMessage = new HashMap<String, String>();
        systemMessage.put("role", "system");
        systemMessage.put("content", systemPrompt(multiple));
        messages.add(systemMessage);

        Map<String, String> userMessage = new HashMap<String, String>();
        userMessage.put("role", "user");
        userMessage.put("content", text);
        messages.add(userMessage);

        // thinking 必须是对象。先转成字符串再放入 body，智谱无法按对象反序列化。
        JSONObject thinkingConfig = new JSONObject();
        thinkingConfig.put("type", "disabled");

        JSONObject body = new JSONObject();
        body.put("thinking", thinkingConfig);
        String[] aiModels = translateConfig.getAiModel().split(",");
        body.put("model", aiModels[0]);
//        body.put("model", translateConfig.getAiModel());
        body.put("messages", messages);
        body.put("temperature", 0.1);
        if (multiple) {
            body.put("max_tokens", 8192);
        }
        return body;
    }

    @Override
    protected JSONObject parseResponse(boolean multiple, ResponseEntity<String> response) {
        return chatContent(response, "智谱");
    }

    /**
     * 取出对话接口 choices[0].message.content。
     *
     * @param response 原始响应
     * @param name 日志里的厂商名
     * @return data 为模型输出；缺少 choices 时返回 null
     */
    static JSONObject chatContent(ResponseEntity<String> response, String name) {
        if (response == null || response.getBody() == null) {
            return null;
        }
        JSONObject root = JSONObject.parseObject(response.getBody());
        JSONArray choices = root == null ? null : root.getJSONArray("choices");
        if (choices == null || choices.isEmpty()) {
            log.info("{}翻译结果缺少 choices", name);
            return null;
        }
        JSONObject message = choices.getJSONObject(0).getJSONObject("message");
        String content = message == null ? null : PushUtils.trimToNull(message.getString("content"));
        if (content == null) {
            log.info("{}翻译结果缺少 content", name);
            return null;
        }
        JSONObject result = new JSONObject();
        result.put("data", content);
        return result;
    }
}
