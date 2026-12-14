package com.yshan.push.channel;

import lombok.Data;

@Data
public class OfficialPublishResult {

    private boolean success;
    private boolean configured;
    private String resultCode;
    private String errorMessage;
    private String responseSummary;
    private String platformPostId;
    private String platformPostUrl;

    public static OfficialPublishResult ok(String postId, String postUrl, String summary) {
        OfficialPublishResult result = new OfficialPublishResult();
        result.setSuccess(true);
        result.setConfigured(true);
        result.setResultCode("OK");
        result.setPlatformPostId(postId);
        result.setPlatformPostUrl(postUrl);
        result.setResponseSummary(summary);
        return result;
    }

    public static OfficialPublishResult fail(String code, String message, String summary, boolean configured) {
        OfficialPublishResult result = new OfficialPublishResult();
        result.setSuccess(false);
        result.setConfigured(configured);
        result.setResultCode(code);
        result.setErrorMessage(message);
        result.setResponseSummary(summary);
        return result;
    }
}
