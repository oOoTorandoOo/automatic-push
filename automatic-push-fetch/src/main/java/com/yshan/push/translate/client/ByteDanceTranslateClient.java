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
 * 豆包翻译模型 doubao-seed-translation。
 * POST {@code https://ark.cn-beijing.volces.com/api/v3/responses}。
 * 该模型的 {@code input.content} 只能有一条，也不适合把多条原文拼进同一段 text：
 * 分隔标记会被当成正文译掉，译文无法再对回列表。因此每次请求只翻一条，
 * 上层仍按列表顺序分批调用，对齐靠下标而不是靠标记。
 */
@Slf4j
@Component
public class ByteDanceTranslateClient extends TranslateService {

    private static final String DEFAULT_URL = "https://ark.cn-beijing.volces.com/api/v3/responses";
    private static final String DEFAULT_MODEL = "doubao-seed-translation-250915";
    /** 模型不支持一次请求多条。 */
    private static final int BATCH_ITEMS = 1;
    private static final int CHAR_BUDGET = 1000;

    @Override
    public TranslatorTypeEnum translatorType() {
        return TranslatorTypeEnum.DOUBAO;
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
        if (url == null || url.endsWith("/chat/completions")) {
            return DEFAULT_URL;
        }
        return url;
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
        String source = text;
        if (multiple) {
            JSONArray sources = JSONArray.parseArray(text);
            if (sources == null || sources.isEmpty()) {
                source = "";
            } else {
                // 分批上限已是 1。若仍收到多条，只取第一条，避免再触发 content 数组报错。
                source = sources.getString(0);
                if (sources.size() > 1) {
                    log.info("豆包翻译模型一次只能翻一条，本批{}条只发送第1条", sources.size());
                }
            }
        }
        JSONObject item = new JSONObject();
        item.put("type", "input_text");
        item.put("text", source == null ? "" : source);
        JSONObject options = new JSONObject();
        options.put("target_language", "zh");
        item.put("translation_options", options);
        JSONArray content = new JSONArray();
        content.add(item);
        JSONObject message = new JSONObject();
        message.put("role", "user");
        message.put("content", content);
        JSONArray input = new JSONArray();
        input.add(message);

        String model = PushUtils.trimToNull(translateConfig.getAiModel());
        JSONObject body = new JSONObject();
        body.put("model", model == null ? DEFAULT_MODEL : model);
        body.put("input", input);
        return body;
    }

    @Override
    protected JSONObject parseResponse(boolean multiple, ResponseEntity<String> response) {
        if (response == null || response.getBody() == null) {
            return null;
        }
        JSONObject root = JSONObject.parseObject(response.getBody());
        JSONArray output = root == null ? null : root.getJSONArray("output");
        if (output == null || output.isEmpty()) {
            log.info("豆包翻译结果缺少 output");
            return null;
        }
        String translated = joinOutputText(output);
        if (translated == null) {
            log.info("豆包翻译结果缺少 output_text");
            return null;
        }
        JSONObject result = new JSONObject();
        if (!multiple) {
            result.put("data", translated);
            return result;
        }
        JSONArray texts = new JSONArray();
        texts.add(translated);
        result.put("data", texts.toJSONString());
        return result;
    }

    @Override
    protected boolean quotaExhausted(int status, String body) {
        if (body == null || body.contains("\"output_text\"")) {
            return false;
        }
        String lower = body.toLowerCase();
        return body.contains("额度") || body.contains("欠费") || body.contains("余额不足")
                || lower.contains("insufficient_quota") || lower.contains("quota");
    }

    private String joinOutputText(JSONArray output) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < output.size(); i++) {
            appendOutputText(output.getJSONObject(i), builder);
        }
        return PushUtils.trimToNull(builder.toString());
    }

    private void appendOutputText(JSONObject item, StringBuilder builder) {
        if (item == null) {
            return;
        }
        Object content = item.get("content");
        if (content instanceof JSONArray) {
            JSONArray parts = (JSONArray) content;
            for (int i = 0; i < parts.size(); i++) {
                JSONObject part = parts.getJSONObject(i);
                if (part == null || !"output_text".equals(part.getString("type"))) {
                    continue;
                }
                if (builder.length() > 0) {
                    builder.append('\n');
                }
                builder.append(part.getString("text") == null ? "" : part.getString("text"));
            }
            return;
        }
        if (content instanceof String) {
            if (builder.length() > 0) {
                builder.append('\n');
            }
            builder.append((String) content);
        }
    }
}
