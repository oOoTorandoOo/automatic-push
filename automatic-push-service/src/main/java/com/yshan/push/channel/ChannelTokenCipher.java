package com.yshan.push.channel;

import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.symmetric.AES;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/**
 * 渠道令牌解密。密钥来自配置 push.channel.token-aes-key，缺失时不解密、不发布。
 */
@Slf4j
@Component
public class ChannelTokenCipher {

    @Value("${push.channel.token-aes-key:}")
    private String aesKey;

    public boolean isConfigured() {
        return StringUtils.isNotBlank(aesKey);
    }

    public String encrypt(String plainText) {
        if (StringUtils.isBlank(plainText)) {
            return "";
        }
        if (StringUtils.isBlank(aesKey)) {
            throw new IllegalStateException("未配置 push.channel.token-aes-key，无法加密存储密钥");
        }
        AES aes = SecureUtil.aes(keyBytes());
        return aes.encryptHex(plainText);
    }

    public String decrypt(String cipherText) {
        if (StringUtils.isBlank(cipherText)) {
            return null;
        }
        // 若库内暂存的是明文占位，且未配置密钥，仍不向外调用官方 API
        if (StringUtils.isBlank(aesKey)) {
            log.warn("未配置 push.channel.token-aes-key，无法解密渠道令牌");
            return null;
        }
        try {
            AES aes = SecureUtil.aes(keyBytes());
            return aes.decryptStr(cipherText);
        } catch (Exception e) {
            log.warn("密钥或令牌解密失败");
            return null;
        }
    }

    private byte[] keyBytes() {
        byte[] keyBytes = aesKey.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length != 16 && keyBytes.length != 24 && keyBytes.length != 32) {
            keyBytes = SecureUtil.md5(aesKey).substring(0, 16).getBytes(StandardCharsets.UTF_8);
        }
        return keyBytes;
    }
}
