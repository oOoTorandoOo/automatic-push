package com.yshan.push.ai;

import org.springframework.stereotype.Component;

/**
 * OpenAI 官方 chat/completions。
 */
@Component
public class OpenAIChatClient extends OpenAiCompatibleChatClient {

    @Override
    public String providerCode() {
        return "openai";
    }

    @Override
    protected String defaultBaseUrl() {
        return "https://api.openai.com/v1";
    }

    @Override
    protected String defaultModel() {
        return "gpt-4o-mini";
    }
}
