package com.yshan.push.translate.vo;

import com.alibaba.fastjson.JSONObject;
import com.yshan.push.translate.service.TranslateService;
import com.yshan.push.utils.PushUtils;
import lombok.Data;

@Data
public class CallResult {
    private JSONObject body;
    private boolean rateLimited;
    /** 厂商明确拒绝继续计费。 */
    private boolean quotaExhausted;
    /** 本次成功响应对应的字符数或 token 数。失败时为 0。 */
    private int usageAmount;

    public CallResult(JSONObject body, boolean rateLimited) {
        this(body, rateLimited, false, 0);
    }

    public CallResult(JSONObject body, boolean rateLimited, boolean quotaExhausted, int usageAmount) {
        this.body = body;
        this.rateLimited = rateLimited;
        this.quotaExhausted = quotaExhausted;
        this.usageAmount = usageAmount;
    }

    public CallResult ok(JSONObject body) {
        return new CallResult(body, false);
    }

    public CallResult fail(boolean rateLimited) {
        return new CallResult(null, rateLimited);
    }

    public String data() {
        if (body == null) {
            return null;
        }
        return PushUtils.trimToNull(body.getString("data"));
    }

}
