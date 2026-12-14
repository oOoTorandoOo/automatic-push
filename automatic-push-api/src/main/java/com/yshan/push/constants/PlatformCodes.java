package com.yshan.push.constants;

/**
 * 发布平台编码与前端预置对齐：x、instagram、toutiao、douyin、xiaohongshu。
 * 比较与存储按小写；兼容历史大小写。
 */
public final class PlatformCodes {

    private PlatformCodes() {
    }

    public static String apiCode(String raw) {
        if (raw == null) {
            return "";
        }
        String value = raw.trim();
        if (value.length() == 0) {
            return "";
        }
        if ("x".equalsIgnoreCase(value) || "twitter".equalsIgnoreCase(value)) {
            return PushBizConstants.PLATFORM_X;
        }
        if ("instagram".equalsIgnoreCase(value) || "ins".equalsIgnoreCase(value)) {
            return PushBizConstants.PLATFORM_INSTAGRAM;
        }
        if ("toutiao".equalsIgnoreCase(value) || "今日头条".equals(value)) {
            return PushBizConstants.PLATFORM_TOUTIAO;
        }
        if ("douyin".equalsIgnoreCase(value) || "抖音".equals(value)) {
            return PushBizConstants.PLATFORM_DOUYIN;
        }
        if ("xiaohongshu".equalsIgnoreCase(value) || "xhs".equalsIgnoreCase(value) || "小红书".equals(value)) {
            return PushBizConstants.PLATFORM_XIAOHONGSHU;
        }
        return value.toLowerCase();
    }

    public static boolean same(String a, String b) {
        return apiCode(a).equals(apiCode(b));
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().length() == 0;
    }
}
