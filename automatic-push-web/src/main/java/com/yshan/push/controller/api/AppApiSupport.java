package com.yshan.push.controller.api;

import com.yshan.common.core.util.R;
import com.yshan.push.exception.AppBizException;

import java.util.HashMap;
import java.util.Map;

/**
 * 将业务校验异常转换为统一返回体。AppBizException 在 data.errorCode 中带回稳定错误码。
 */
final class AppApiSupport {

    private AppApiSupport() {
    }

    static R failOnBusiness(Exception e) {
        if (e instanceof AppBizException) {
            AppBizException biz = (AppBizException) e;
            Map<String, String> data = new HashMap<String, String>();
            data.put("errorCode", biz.getErrorCode());
            R result = R.failed(biz.getMessage());
            result.setData(data);
            return result;
        }
        if (e instanceof IllegalArgumentException || e instanceof IllegalStateException) {
            return R.failed(e.getMessage());
        }
        throw asUnchecked(e);
    }

    static RuntimeException asUnchecked(Exception e) {
        if (e instanceof RuntimeException) {
            return (RuntimeException) e;
        }
        return new RuntimeException(e);
    }
}
