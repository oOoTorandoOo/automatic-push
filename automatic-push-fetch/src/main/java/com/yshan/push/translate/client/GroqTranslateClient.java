package com.yshan.push.translate.client;

import com.alibaba.fastjson.JSONObject;
import com.yshan.push.enums.TranslatorTypeEnum;
import com.yshan.push.translate.entity.TranslateConfig;
import com.yshan.push.translate.service.TranslateService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Groq OpenAI 兼容对话翻译。多条文本用编号 JSON 合并，按编号回写。
 * openai/gpt-oss-20b
 * openai/gpt-oss-120b
 * qwen/qwen3.8-27b
 *
 * 提额技巧：Groq 的免费额度是按单个模型独立计算的（具体规则可参考 Groq 官方限流文档）。
 * 在代码里将这 3 个模型做成轮询池，每日可用免费额度直接翻 3 倍（达 60 万 Tokens/天），且遇到单个模型 429 时可无缝切换下一个。
 *
 */
@Slf4j
@Component
public class GroqTranslateClient extends TranslateService {

    @Override
    public TranslatorTypeEnum translatorType() {
        return TranslatorTypeEnum.GROQ;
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

        JSONObject body = new JSONObject();
        String[] aiModels = translateConfig.getAiModel().split(",");
        body.put("model", aiModels[0]);
        body.put("messages", messages);
        body.put("temperature", 0.1);
        if (multiple) {
            body.put("max_tokens", 8192);
        }
        return body;
    }

    @Override
    protected JSONObject parseResponse(boolean multiple, ResponseEntity<String> response) {
        return ZhipuTranslateClient.chatContent(response, "Groq");
    }
}
