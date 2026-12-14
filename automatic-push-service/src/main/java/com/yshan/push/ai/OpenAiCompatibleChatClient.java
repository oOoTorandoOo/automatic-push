package com.yshan.push.ai;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * OpenAI Chat Completions 兼容协议。DeepSeek、OpenAI、Grok 共用。
 */
@Slf4j
public abstract class OpenAiCompatibleChatClient extends AiChatService {

    protected abstract String defaultBaseUrl();

    protected abstract String defaultModel();

    @Override
    public AiChatResult chat(String apiUrl, String apiKey, String model, String systemPrompt, String userPrompt,
                              boolean remote) {
        String provider = providerCode();
        if (StringUtils.isBlank(apiKey)) {
            return AiChatResult.fail(provider + " API Key 缺失");
        }
        String url = buildUrl(apiUrl);
        JSONObject payload = new JSONObject();
        payload.put("model", StringUtils.defaultIfBlank(model, defaultModel()));
        List<JSONObject> messages = new ArrayList<JSONObject>();
        if (StringUtils.isNotBlank(systemPrompt)) {
            JSONObject system = new JSONObject();
            system.put("role", "system");
            system.put("content", systemPrompt);
            messages.add(system);
        }
        JSONObject user = new JSONObject();
        user.put("role", "user");
        user.put("content", userPrompt);
        messages.add(user);
        payload.put("messages", messages);
        payload.put("temperature", 0.7);
        payload.put("stream", Boolean.FALSE);

        try {
            log.info("调用 {} API，外网代理={}，请求url:{}，请求参数：{}", provider, remote, url, payload.toJSONString());
            AiHttpSupport.HttpText response = postJson(url,
                    Collections.singletonMap("Authorization", "Bearer " + apiKey),
                    payload.toJSONString(), remote);
            log.info("调用 {} API，HTTP {}，响应报文：{}", provider, response.getStatus(),
                    response.getBody() == null ? "接口未返回数据" : response.getBody());
            JSONObject json = StringUtils.isBlank(response.getBody()) ? new JSONObject() : JSON.parseObject(response.getBody());
            if (!response.isOk()) {
                return AiChatResult.fail(extractError(provider, json, response.getStatus()));
            }
            String content = readContent(json);
            if (StringUtils.isBlank(content)) {
                return AiChatResult.fail(provider + " 未返回生成结果");
            }
            Integer tokens = null;
            JSONObject usage = json.getJSONObject("usage");
            if (usage != null) {
                tokens = usage.getInteger("total_tokens");
            }
            return AiChatResult.ok(content.trim(), payload.getString("model"), tokens);
        } catch (Exception e) {
            log.warn("调用 {} API 异常: {}", provider, e.getMessage());
            return AiChatResult.fail("调用 " + provider + " API 异常，请稍后重试");
        }
    }

    private String readContent(JSONObject json) {
        JSONArray choices = json.getJSONArray("choices");
        if (choices == null || choices.isEmpty()) {
            return null;
        }
        JSONObject message = choices.getJSONObject(0).getJSONObject("message");
        if (message == null) {
            return null;
        }
        Object content = message.get("content");
        if (content instanceof String) {
            return (String) content;
        }
        if (content instanceof JSONArray) {
            StringBuilder sb = new StringBuilder();
            JSONArray parts = (JSONArray) content;
            for (int i = 0; i < parts.size(); i++) {
                Object part = parts.get(i);
                if (part instanceof String) {
                    sb.append(part);
                } else if (part instanceof JSONObject) {
                    String text = ((JSONObject) part).getString("text");
                    if (text != null) {
                        sb.append(text);
                    }
                }
            }
            return sb.toString();
        }
        return content == null ? null : String.valueOf(content);
    }

    private String buildUrl(String apiUrl) {
        String base = StringUtils.defaultIfBlank(apiUrl, defaultBaseUrl()).trim();
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        if (base.endsWith("/chat/completions")) {
            return base;
        }
        return base + "/chat/completions";
    }

    private String extractError(String provider, JSONObject json, int status) {
        if (json != null && json.getJSONObject("error") != null) {
            String msg = json.getJSONObject("error").getString("message");
            if (StringUtils.isNotBlank(msg)) {
                return provider + " 返回错误：" + msg;
            }
        }
        return provider + " API HTTP " + status;
    }
}
