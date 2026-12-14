package com.yshan.push.ai;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.Collections;

/**
 * Google Gemini generateContent。
 */
@Slf4j
@Component
public class GeminiChatClient extends AiChatService {

    @Override
    public String providerCode() {
        return "gemini";
    }

    @Override
    public String[] aliases() {
        return new String[]{"google"};
    }

    @Override
    public AiChatResult chat(String apiUrl, String apiKey, String model, String systemPrompt, String userPrompt,
                              boolean remote) {
        if (StringUtils.isBlank(apiKey)) {
            return AiChatResult.fail("Gemini API Key 缺失");
        }
        String modelName = StringUtils.defaultIfBlank(model, "gemini-2.0-flash");
        String url = buildUrl(apiUrl, modelName);
        JSONObject payload = new JSONObject();
        if (StringUtils.isNotBlank(systemPrompt)) {
            JSONObject system = new JSONObject();
            JSONArray parts = new JSONArray();
            JSONObject part = new JSONObject();
            part.put("text", systemPrompt);
            parts.add(part);
            system.put("parts", parts);
            payload.put("systemInstruction", system);
        }
        JSONArray contents = new JSONArray();
        JSONObject user = new JSONObject();
        user.put("role", "user");
        JSONArray userParts = new JSONArray();
        JSONObject userPart = new JSONObject();
        userPart.put("text", userPrompt);
        userParts.add(userPart);
        user.put("parts", userParts);
        contents.add(user);
        payload.put("contents", contents);
        JSONObject generation = new JSONObject();
        generation.put("temperature", 0.7);
        payload.put("generationConfig", generation);

        try {
            log.info("调用 Gemini API，外网代理={}，请求url:{}，模型:{}", remote, url, modelName);
            AiHttpSupport.HttpText response = postJson(url,
                    Collections.singletonMap("x-goog-api-key", apiKey),
                    payload.toJSONString(), remote);
            log.info("调用 Gemini API，HTTP {}，响应长度:{}", response.getStatus(),
                    response.getBody() == null ? 0 : response.getBody().length());
            JSONObject json = StringUtils.isBlank(response.getBody()) ? new JSONObject() : JSON.parseObject(response.getBody());
            if (!response.isOk()) {
                return AiChatResult.fail(extractError(json, response.getStatus()));
            }
            String content = readText(json);
            if (StringUtils.isBlank(content)) {
                return AiChatResult.fail("Gemini 未返回生成结果");
            }
            Integer tokens = null;
            JSONObject usage = json.getJSONObject("usageMetadata");
            if (usage != null) {
                tokens = usage.getInteger("totalTokenCount");
            }
            return AiChatResult.ok(content.trim(), modelName, tokens);
        } catch (Exception e) {
            log.warn("调用 Gemini API 异常: {}", e.getMessage());
            return AiChatResult.fail("调用 Gemini API 异常，请稍后重试");
        }
    }

    private String buildUrl(String apiUrl, String modelName) {
        String base = StringUtils.defaultIfBlank(apiUrl, "https://generativelanguage.googleapis.com/v1beta").trim();
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        if (base.contains(":generateContent")) {
            return base;
        }
        return base + "/models/" + modelName + ":generateContent";
    }

    private String readText(JSONObject json) {
        JSONArray candidates = json.getJSONArray("candidates");
        if (candidates == null || candidates.isEmpty()) {
            return null;
        }
        JSONObject content = candidates.getJSONObject(0).getJSONObject("content");
        if (content == null) {
            return null;
        }
        JSONArray parts = content.getJSONArray("parts");
        if (parts == null || parts.isEmpty()) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.size(); i++) {
            String text = parts.getJSONObject(i).getString("text");
            if (text != null) {
                sb.append(text);
            }
        }
        return sb.toString();
    }

    private String extractError(JSONObject json, int status) {
        if (json != null && json.getJSONObject("error") != null) {
            String msg = json.getJSONObject("error").getString("message");
            if (StringUtils.isNotBlank(msg)) {
                return "Gemini 返回错误：" + msg;
            }
        }
        return "Gemini API HTTP " + status;
    }
}
