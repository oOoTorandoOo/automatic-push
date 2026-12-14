package com.yshan.push.translate.client;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yshan.push.enums.TranslatorTypeEnum;
import com.yshan.push.translate.entity.TranslateConfig;
import com.yshan.push.translate.service.TranslateService;
import com.yshan.push.utils.PushUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 百度通用文本翻译。POST {@code https://fanyi-api.baidu.com/api/trans/vip/translate}。
 * appid 用 clientId，密钥优先 clientSecret，为空时用 apiKey。
 * sign = MD5(appid + q + salt + secret)，32 位小写。
 * <p>
 * 经典接口只有一个 q，不是 JSON 数组。多条用换行拼进同一个 q。
 * 返回的 trans_result 条数与发送条数一致时按顺序取 dst；
 * 只有一条时再按换行拆开，行数必须一致，否则视为失败，避免错位回写。
 */
@Slf4j
@Component
public class BaiduTranslateClient extends TranslateService {

    private static final String DEFAULT_URL = "https://fanyi-api.baidu.com/api/trans/vip/translate";
    /** 通用翻译 q 大约 6000 字符，留出签名余量。 */
    private static final int CHAR_BUDGET = 5000;
    private static final int BATCH_ITEMS = 40;
    /** 本次 q 里有几条原文。解析响应用，请求结束即清掉。 */
    private final ThreadLocal<Integer> batchExpect = new ThreadLocal<Integer>();

    @Override
    public TranslatorTypeEnum translatorType() {
        return TranslatorTypeEnum.BAIDU;
    }

    @Override
    protected boolean alignByOrder() {
        return true;
    }

    @Override
    protected int maxBatchItems() {
        return BATCH_ITEMS;
    }

    @Override
    protected int maxBatchChars() {
        return CHAR_BUDGET;
    }

    @Override
    protected String requestUrl(TranslateConfig translateConfig) {
        String url = PushUtils.trimToNull(translateConfig.getRequestUrl());
        return url == null ? DEFAULT_URL : url;
    }

    @Override
    protected HttpHeaders buildHeaders(TranslateConfig translateConfig) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("application/x-www-form-urlencoded;charset=UTF-8"));
        return headers;
    }

    @Override
    protected JSONObject buildRequestBody(TranslateConfig translateConfig, String text, String targetLang,
                                          boolean multiple) {
        List<String> lines = sourceLines(text, multiple);
        batchExpect.set(Integer.valueOf(lines.size()));
        StringBuilder query = new StringBuilder();
        for (int i = 0; i < lines.size(); i++) {
            if (i > 0) {
                query.append('\n');
            }
            query.append(lines.get(i));
        }
        String q = query.toString();
        String appId = translateConfig.getClientId() == null ? "" : translateConfig.getClientId();
        String secret = PushUtils.trimToNull(translateConfig.getClientSecret());
        if (secret == null) {
            secret = translateConfig.getApiKey() == null ? "" : translateConfig.getApiKey();
        }
        String salt = String.valueOf(ThreadLocalRandom.current().nextInt(100000, 1000000000));
        JSONObject body = new JSONObject();
        body.put("q", q);
        body.put("from", "auto");
        body.put("to", "zh");
        body.put("appid", appId);
        body.put("salt", salt);
        body.put("sign", md5Hex(appId + q + salt + secret));
        return body;
    }

    @Override
    protected JSONObject parseResponse(boolean multiple, ResponseEntity<String> response) {
        Integer expected = batchExpect.get();
        batchExpect.remove();
        if (response == null || response.getBody() == null) {
            return null;
        }
        JSONObject root = JSONObject.parseObject(response.getBody());
        if (root == null || root.getString("error_code") != null) {
            log.info("百度翻译失败，error_code={}", root == null ? null : root.getString("error_code"));
            return null;
        }
        JSONArray trans = root.getJSONArray("trans_result");
        if (trans == null || trans.isEmpty()) {
            log.info("百度翻译结果缺少 trans_result");
            return null;
        }
        JSONObject result = new JSONObject();
        if (!multiple) {
            JSONObject first = trans.getJSONObject(0);
            result.put("data", first == null ? null : first.getString("dst"));
            return result;
        }
        int expect = expected == null ? trans.size() : expected.intValue();
        JSONArray texts = new JSONArray();
        if (trans.size() == expect) {
            for (int i = 0; i < trans.size(); i++) {
                JSONObject item = trans.getJSONObject(i);
                texts.add(item == null ? "" : item.getString("dst"));
            }
        } else if (trans.size() == 1 && expect > 1) {
            JSONObject only = trans.getJSONObject(0);
            String[] lines = splitLines(only == null ? null : only.getString("dst"));
            if (lines.length != expect) {
                log.info("百度译文行数与原文不一致，期望{}条，实际{}条", expect, lines.length);
                texts = new JSONArray();
            } else {
                for (int i = 0; i < lines.length; i++) {
                    texts.add(lines[i]);
                }
            }
        } else {
            log.info("百度译文条数与原文不一致，期望{}条，实际{}条", expect, trans.size());
        }
        result.put("data", texts.toJSONString());
        return result;
    }

    @Override
    protected boolean quotaExhausted(int status, String body) {
        return "54004".equals(errorCode(body));
    }

    @Override
    protected boolean vendorRetryable(String body) {
        String code = errorCode(body);
        return "54003".equals(code) || "52001".equals(code) || "52002".equals(code) || "54005".equals(code);
    }

    private String errorCode(String body) {
        if (body == null || !body.contains("error_code")) {
            return null;
        }
        try {
            JSONObject json = JSONObject.parseObject(body.trim());
            return json == null ? null : json.getString("error_code");
        } catch (Exception ex) {
            log.info("解析百度错误码失败", ex);
            return null;
        }
    }

    private List<String> sourceLines(String text, boolean multiple) {
        List<String> lines = new ArrayList<String>();
        if (!multiple) {
            lines.add(text == null ? "" : text);
            return lines;
        }
        JSONArray array = JSONArray.parseArray(text);
        if (array == null) {
            lines.add(text == null ? "" : text);
            return lines;
        }
        for (int i = 0; i < array.size(); i++) {
            String line = array.getString(i);
            lines.add(line == null ? "" : line);
        }
        return lines;
    }

    private static String[] splitLines(String dst) {
        if (dst == null) {
            return new String[0];
        }
        String[] lines = dst.split("\\r?\\n", -1);
        if (lines.length > 0 && lines[lines.length - 1].isEmpty()) {
            return Arrays.copyOf(lines, lines.length - 1);
        }
        return lines;
    }

    private static String md5Hex(String raw) {
        try {
            MessageDigest digest = MessageDigest.getInstance("MD5");
            byte[] bytes = digest.digest(raw.getBytes(StandardCharsets.UTF_8));
            char[] hex = new char[bytes.length * 2];
            char[] digits = "0123456789abcdef".toCharArray();
            for (int i = 0; i < bytes.length; i++) {
                int value = bytes[i] & 0xff;
                hex[i * 2] = digits[value >>> 4];
                hex[i * 2 + 1] = digits[value & 0x0f];
            }
            return new String(hex);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("MD5 不可用", ex);
        }
    }
}
