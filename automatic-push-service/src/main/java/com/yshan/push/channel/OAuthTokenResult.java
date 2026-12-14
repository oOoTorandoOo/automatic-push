package com.yshan.push.channel;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OAuthTokenResult {

    private boolean success;
    private String errorMessage;
    private String accessToken;
    private String refreshToken;
    private LocalDateTime expireTime;
    private String scope;
    private String platformUserId;
    private String platformUsername;
    private String platformNickname;
    private String avatarUrl;
    private String responseSummary;

    public static OAuthTokenResult fail(String message) {
        OAuthTokenResult result = new OAuthTokenResult();
        result.setSuccess(false);
        result.setErrorMessage(message);
        return result;
    }
}
