package com.yshan.push.ai;

import lombok.Data;

@Data
public class AiChatResult {

    private boolean success;
    private String content;
    private String model;
    private String errorMessage;
    private Integer tokenCount;

    public static AiChatResult ok(String content, String model, Integer tokenCount) {
        AiChatResult result = new AiChatResult();
        result.setSuccess(true);
        result.setContent(content);
        result.setModel(model);
        result.setTokenCount(tokenCount == null ? 0 : tokenCount);
        return result;
    }

    public static AiChatResult fail(String message) {
        AiChatResult result = new AiChatResult();
        result.setSuccess(false);
        result.setErrorMessage(message);
        result.setTokenCount(0);
        return result;
    }
}
