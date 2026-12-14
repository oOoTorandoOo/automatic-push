package com.yshan.push.translate.support;

import com.alibaba.fastjson.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.Map;

/**
 * 表单编码。阿里云 RPC 签名和真正发出的正文共用同一套百分号编码，避免签名和请求不一致。
 */
public final class FormEncode {

    private FormEncode() {
    }

    /**
     * 把 JSON 对象编码成 {@code application/x-www-form-urlencoded} 正文。
     *
     * @param body 字段都是字符串的请求参数
     * @return 编码后的正文；没有字段时返回空串
     */
    public static String encode(JSONObject body) {
        if (body == null || body.isEmpty()) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        for (String key : body.keySet()) {
            if (builder.length() > 0) {
                builder.append('&');
            }
            Object value = body.get(key);
            builder.append(percentEncode(key));
            builder.append('=');
            builder.append(percentEncode(value == null ? "" : String.valueOf(value)));
        }
        return builder.toString();
    }

    /**
     * 按阿里云规则拼规范化查询串。调用方需要先把参数按 key 排好序。
     *
     * @param sorted 已排序的参数，值是原文
     * @return {@code key=value&key2=value2}，key 和 value 都已编码
     */
    public static String canonicalize(Map<String, String> sorted) {
        StringBuilder builder = new StringBuilder();
        if (sorted == null) {
            return "";
        }
        for (Map.Entry<String, String> entry : sorted.entrySet()) {
            if (builder.length() > 0) {
                builder.append('&');
            }
            builder.append(percentEncode(entry.getKey()));
            builder.append('=');
            builder.append(percentEncode(entry.getValue() == null ? "" : entry.getValue()));
        }
        return builder.toString();
    }

    /**
     * 阿里云百分号编码：空格是 {@code %20}，星号是 {@code %2A}，波浪号不编码。
     *
     * @param value 原文
     * @return 编码结果
     */
    public static String percentEncode(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        try {
            return URLEncoder.encode(value, "UTF-8")
                    .replace("+", "%20")
                    .replace("*", "%2A")
                    .replace("%7E", "~");
        } catch (UnsupportedEncodingException ex) {
            throw new IllegalStateException("UTF-8 不可用", ex);
        }
    }
}
