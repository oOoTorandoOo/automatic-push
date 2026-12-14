package com.yshan.push.constants;

/**
 * 稳定业务错误码，供前端提示与跳转。配合返回体 data.errorCode。
 */
public final class AppErrorCodes {

    private AppErrorCodes() {
    }

    public static final String ASSETS_MODEL_NOT_SELECTED = "ASSETS_NOT_FOUND";

    public static final String AI_MODEL_NOT_SELECTED = "AI_MODEL_NOT_SELECTED";
    public static final String AI_PLATFORM_KEY_MISSING = "AI_PLATFORM_KEY_MISSING";
    public static final String AI_USER_KEY_MISSING = "AI_USER_KEY_MISSING";
    public static final String AI_MODEL_NOT_IMPLEMENTED = "AI_MODEL_NOT_IMPLEMENTED";
    public static final String AI_QUOTA_EXCEEDED = "AI_QUOTA_EXCEEDED";
    public static final String AI_SOURCE_EMPTY = "AI_SOURCE_EMPTY";
    public static final String AI_GENERATE_FAILED = "AI_GENERATE_FAILED";
    public static final String AI_CIPHER_MISSING = "AI_CIPHER_MISSING";

    public static final String BIND_OAUTH_NOT_CONFIGURED = "BIND_OAUTH_NOT_CONFIGURED";
    public static final String BIND_OAUTH_STATE_INVALID = "BIND_OAUTH_STATE_INVALID";
    public static final String BIND_OAUTH_FAILED = "BIND_OAUTH_FAILED";
    public static final String BIND_PLATFORM_UNSUPPORTED = "BIND_PLATFORM_UNSUPPORTED";
    public static final String BIND_CIPHER_MISSING = "BIND_CIPHER_MISSING";
}
