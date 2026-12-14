package com.yshan.push.exception;

/**
 * 带稳定错误码的业务异常。
 */
public class AppBizException extends IllegalStateException {

    private static final long serialVersionUID = 1L;

    private final String errorCode;

    public AppBizException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
