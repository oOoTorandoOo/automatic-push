package com.yshan.push.http;

/**
 * 内容源 is_proxy。只有 1 走外网 Feign，null 和 0 保持本机直连。
 */
public final class SourceHttpProxy {

    private SourceHttpProxy() {
    }

    /**
     * @param isProxy 内容源上的 is_proxy，未配置时为 null
     * @return isProxy 等于 1 时返回 true
     */
    public static boolean enabled(Integer isProxy) {
        return isProxy != null && isProxy.intValue() == 1;
    }
}