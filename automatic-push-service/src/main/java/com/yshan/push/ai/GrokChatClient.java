package com.yshan.push.ai;

import org.springframework.stereotype.Component;

/**
 * xAI Grok，协议与 OpenAI chat/completions 兼容。
 */
@Component
public class GrokChatClient extends OpenAiCompatibleChatClient {

    @Override
    public String providerCode() {
        return "grok";
    }

    @Override
    public String[] aliases() {
        return new String[]{"xai"};
    }

    @Override
    protected String defaultBaseUrl() {
        return "https://api.x.ai/v1";
    }

    @Override
    protected String defaultModel() {
        return "grok-2-latest";
    }
}
