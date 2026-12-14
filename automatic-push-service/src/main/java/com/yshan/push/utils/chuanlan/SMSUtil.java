package com.yshan.push.utils.chuanlan;

import org.apache.commons.codec.digest.HmacUtils;

import java.util.Arrays;

/**
 * 创蓝短信签名工具，从信号蜂巢精简移植，仅保留官方 API 签名方法。
 */
public class SMSUtil {

    public static String makeCLSmsSignature(String md5Password, String timestamp, String nonce) {
        String str = generateStr(md5Password, timestamp, nonce);
        return HmacUtils.hmacSha256Hex(md5Password, str.replaceAll("\\s+", ""));
    }

    public static String generateStr(String md5Password, String timestamp, String nonce) {
        String[] array = new String[] { md5Password, timestamp, nonce };
        Arrays.sort(array);
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < 3; i++) {
            sb.append(array[i]);
        }
        return sb.toString();
    }
}
