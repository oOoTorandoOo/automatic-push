package com.yshan.push.utils;

import com.alibaba.fastjson.JSONObject;

import java.net.URLEncoder;

public class PushUtils {

    public static String firstNonBlank(String... values) {
        if (values == null) {
            return null;
        }
        for (int i = 0; i < values.length; i++) {
            String value = trimToNull(values[i]);
            if (value != null) {
                return value;
            }
        }
        return null;
    }

    public static String stringValue(JSONObject config, String key, String defaultValue) {
        String value = trimToNull(config.getString(key));
        return value == null ? defaultValue : value;
    }

    public static int intValue(JSONObject config, String key, int defaultValue) {
        Integer value = config.getInteger(key);
        return value == null ? defaultValue : value;
    }

    public static String encode(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8").replace("+", "%20");
        }
        catch (Exception ex) {
            return value;
        }
    }

    public static String safeText(String value) {
        if (value == null) {
            return "";
        }
        return value.replaceAll("(?i)Bearer\\s+\\S+", "Bearer ***");
    }

    public static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static String failureDetail(Throwable error) {
        StringBuilder builder = new StringBuilder();
        Throwable current = error;
        int depth = 0;
        while (current != null && depth < 8) {
            if (builder.length() > 0) {
                builder.append("；");
            }
            builder.append(current.getClass().getSimpleName());
            String message = current.getMessage();
            if (message != null && !message.trim().isEmpty()) {
                builder.append(": ").append(message.trim());
            }
            Throwable next = current.getCause();
            if (next == current) {
                break;
            }
            current = next;
            depth++;
        }
        return builder.toString();
    }


}
