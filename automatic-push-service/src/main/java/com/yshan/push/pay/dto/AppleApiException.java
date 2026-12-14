package com.yshan.push.pay.dto;

/**
 * Apple App Store Server API 调用异常
 */
public class AppleApiException extends RuntimeException {

    private final int rawStatusCode;
    private final String responseBody;

    public AppleApiException(int rawStatusCode, String responseBody) {
        super("Apple API 请求失败: status=" + rawStatusCode + ", body=" + responseBody);
        this.rawStatusCode = rawStatusCode;
        this.responseBody = responseBody;
    }

    public AppleApiException(String message, Throwable cause) {
        super(message, cause);
        this.rawStatusCode = -1;
        this.responseBody = null;
    }

    public int getRawStatusCode() {
        return rawStatusCode;
    }

    public String getResponseBody() {
        return responseBody;
    }
}