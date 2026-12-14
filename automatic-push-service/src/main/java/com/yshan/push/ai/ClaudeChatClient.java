package com.yshan.push.ai;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Anthropic Claude Messages API。
 */
@Slf4j
@Component
public class ClaudeChatClient extends AiChatService {

    @Override
    public String providerCode() {
        return "claude";
    }

    @Override
    public String[] aliases() {
        return new String[]{"anthropic"};
    }

    @Override
    public AiChatResult chat(String apiUrl, String apiKey, String model, String systemPrompt, String userPrompt,
                              boolean remote) {
        if (StringUtils.isBlank(apiKey)) {
            return AiChatResult.fail("Claude API Key 缺失");
        }
        String modelName = StringUtils.defaultIfBlank(model, "claude-sonnet-4-5");
        String url = buildUrl(apiUrl);
        JSONObject payload = new JSONObject();
        payload.put("model", modelName);
        payload.put("max_tokens", 4096);
        payload.put("temperature", 0.7);
        if (StringUtils.isNotBlank(systemPrompt)) {
            payload.put("system", systemPrompt);
        }
        JSONArray messages = new JSONArray();
        JSONObject user = new JSONObject();
        user.put("role", "user");
        user.put("content", userPrompt);
        messages.add(user);
        payload.put("messages", messages);

        Map<String, String> headers = new HashMap<String, String>();
        headers.put("x-api-key", apiKey);
        headers.put("anthropic-version", "2023-06-01");
        try {
            log.info("调用 Claude API，外网代理={}，请求url:{}，模型:{}", remote, url, modelName);
            AiHttpSupport.HttpText response = postJson(url, headers, payload.toJSONString(), remote);
            log.info("调用 Claude API，HTTP {}，响应长度:{}", response.getStatus(),
                    response.getBody() == null ? 0 : response.getBody().length());
            JSONObject json = StringUtils.isBlank(response.getBody()) ? new JSONObject() : JSON.parseObject(response.getBody());
            if (!response.isOk()) {
                return AiChatResult.fail(extractError(json, response.getStatus()));
            }
            String content = readText(json);
            if (StringUtils.isBlank(content)) {
                return AiChatResult.fail("Claude 未返回生成结果");
            }
            Integer tokens = null;
            JSONObject usage = json.getJSONObject("usage");
            if (usage != null) {
                int input = usage.getIntValue("input_tokens");
                int output = usage.getIntValue("output_tokens");
                tokens = input + output;
            }
            return AiChatResult.ok(content.trim(), modelName, tokens);
        } catch (Exception e) {
            log.warn("调用 Claude API 异常: {}", e.getMessage());
            return AiChatResult.fail("调用 Claude API 异常，请稍后重试");
        }
    }

    private String buildUrl(String apiUrl) {
        String base = StringUtils.defaultIfBlank(apiUrl, "https://api.anthropic.com").trim();
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        if (base.endsWith("/v1/messages")) {
            return base;
        }
        return base + "/v1/messages";
    }

    private String readText(JSONObject json) {
        JSONArray content = json.getJSONArray("content");
        if (content == null || content.isEmpty()) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < content.size(); i++) {
            JSONObject block = content.getJSONObject(i);
            if (block == null) {
                continue;
            }
            if ("text".equals(block.getString("type")) || block.getString("text") != null) {
                String text = block.getString("text");
                if (text != null) {
                    sb.append(text);
                }
            }
        }
        return sb.toString();
    }

    private String extractError(JSONObject json, int status) {
        if (json != null && json.getJSONObject("error") != null) {
            String msg = json.getJSONObject("error").getString("message");
            if (StringUtils.isNotBlank(msg)) {
                return "Claude 返回错误：" + msg;
            }
        }
        return "Claude API HTTP " + status;
    }
}
