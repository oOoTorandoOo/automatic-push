package com.yshan.push.translate.support;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Base64;
import java.util.Map;
import java.util.TreeMap;

/**
 * 阿里云 RPC 签名，SignatureVersion 1.0。只依赖 JDK，不引入阿里云 SDK。
 */
public final class AliyunRpcSigner {

    private AliyunRpcSigner() {
    }

    /**
     * 计算 POST 请求的签名。待签名字符串是 {@code POST&%2F&} 再接一次编码后的规范化参数。
     *
     * @param params 除 Signature 以外的全部参数
     * @param accessKeySecret AccessKey Secret，签名时会再拼一个 {@code &}
     * @return Base64 签名
     */
    public static String sign(Map<String, String> params, String accessKeySecret) {
        TreeMap<String, String> sorted = new TreeMap<String, String>();
        if (params != null) {
            sorted.putAll(params);
        }
        sorted.remove("Signature");
        String canonical = FormEncode.canonicalize(sorted);
        String stringToSign = "POST&" + FormEncode.percentEncode("/") + "&" + FormEncode.percentEncode(canonical);
        try {
            Mac mac = Mac.getInstance("HmacSHA1");
            String secret = (accessKeySecret == null ? "" : accessKeySecret) + "&";
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA1"));
            byte[] raw = mac.doFinal(stringToSign.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(raw);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("阿里云签名失败", ex);
        }
    }
}
