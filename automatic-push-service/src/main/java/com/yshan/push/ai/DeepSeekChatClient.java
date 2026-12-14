package com.yshan.push.ai;

import org.springframework.stereotype.Component;

/**
 * DeepSeek 官方 OpenAI 兼容 chat/completions。
 */
@Component
public class DeepSeekChatClient extends OpenAiCompatibleChatClient {

    @Override
    public String providerCode() {
        return "deepseek";
    }

    @Override
    protected String defaultBaseUrl() {
        return "https://api.deepseek.com";
    }

    @Override
    protected String defaultModel() {
        return "deepseek-chat";
    }
}
