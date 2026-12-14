package com.yshan.push.ai;

import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.util.Map;

/**
 * 单个 AI 提供商的对话客户端。
 */
public abstract class AiChatService {

    @Autowired
    private AiHttpSupport aiHttpSupport;

    /**
     * 与 tb_ai_model.model_code 对齐的提供商编码。
     */
    public abstract String providerCode();

    /**
     * 厂商字段上的别名，例如 google、xai、anthropic。
     */
    public String[] aliases() {
        return new String[0];
    }

    /**
     * 调用官方接口生成正文。失败时返回错误信息，不抛出网络异常。
     *
     * @param remote true 时经 RemoteHttpGateway 访问外网
     */
    public abstract AiChatResult chat(String apiUrl, String apiKey, String model, String systemPrompt, String userPrompt,
                                      boolean remote);

    protected AiHttpSupport.HttpText postJson(String url, Map<String, String> headers, String json, boolean remote)
            throws IOException {
        return aiHttpSupport.postJson(url, headers, json, remote);
    }
}
