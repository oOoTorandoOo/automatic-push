package com.yshan.push.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Map;
import java.util.TreeMap;

/**
 * 支付宝通用工具类
 */
@Slf4j
public final class AlipayCommonUtil {

    private static final String SIGN_ALGORITHMS = "SHA256WithRSA";
    private static final String CHARSET = "UTF-8";
    private static final String AES_ALGORITHM = "AES";
    /**
     * 支付宝AES加密默认使用 AES/CBC/PKCS5Padding，IV 为 16 个 0
     */
    private static final String AES_CIPHER = "AES/CBC/PKCS5Padding";
    private static final byte[] AES_IV = new byte[16]; // 支付宝默认IV为16个0

    /**
     * RSA2签名
     *
     * @param params     待签名参数
     * @param privateKey 应用私钥
     * @return 签名结果
     */
    public static String rsa256Sign(Map<String, String> params, String privateKey) {
        try {
            String content = getSignContent(params);
            log.debug("支付宝签名原文: {}", content);

            PrivateKey priKey = getPrivateKeyFromPKCS8("RSA", privateKey);
            Signature signature = Signature.getInstance(SIGN_ALGORITHMS);
            signature.initSign(priKey);
            signature.update(content.getBytes(CHARSET));
            byte[] signed = signature.sign();
            return Base64.getEncoder().encodeToString(signed);
        } catch (Exception e) {
            log.error("支付宝RSA2签名异常", e);
            return null;
        }
    }

    /**
     * RSA2验签
     *
     * @param params    待验签参数
     * @param publicKey 支付宝公钥
     * @param sign      签名
     * @return 验签结果
     */
    public static boolean rsa256Verify(Map<String, String> params, String publicKey, String sign) {
        try {
            String content = getSignContent(params);
            log.debug("支付宝验签原文: {}", content);

            PublicKey pubKey = getPublicKeyFromX509("RSA", publicKey);
            Signature signature = Signature.getInstance(SIGN_ALGORITHMS);
            signature.initVerify(pubKey);
            signature.update(content.getBytes(CHARSET));
            return signature.verify(Base64.getDecoder().decode(sign));
        } catch (Exception e) {
            log.error("支付宝RSA2验签异常", e);
            return false;
        }
    }

    /**
     * 获取签名内容（按key字母排序后拼接）
     */
    public static String getSignContent(Map<String, String> params) {
        if (params == null || params.isEmpty()) {
            return "";
        }
        // 过滤 sign、sign_type 和空值
        Map<String, String> sortedMap = new TreeMap<>();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            if ("sign".equals(key) || "sign_type".equals(key) || value == null || value.isEmpty()) {
                continue;
            }
            sortedMap.put(key, value);
        }

        StringBuilder content = new StringBuilder();
        int index = 0;
        for (Map.Entry<String, String> entry : sortedMap.entrySet()) {
            if (index > 0) {
                content.append("&");
            }
            content.append(entry.getKey()).append("=").append(entry.getValue());
            index++;
        }
        return content.toString();
    }

    /**
     * 将Map转换为URL参数字符串
     */
    public static String mapToQueryString(Map<String, String> params) {
        if (params == null || params.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        int index = 0;
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (index > 0) {
                sb.append("&");
            }
            sb.append(entry.getKey()).append("=").append(entry.getValue());
            index++;
        }
        return sb.toString();
    }

    /**
     * AES加密（支付宝接口内容加密请求使用）
     * <p>
     * 与 SDK AesEncrypt 保持一致：密钥先 Base64 编码，加密时 SDK 内部会 Base64 解码。
     * 使用 AES/CBC/PKCS5Padding 模式，IV 为 16 个 0。
     * </p>
     *
     * @param content 明文内容
     * @param rawAesKey 原始 AES 密钥（与支付宝开放平台设置一致）
     * @return Base64编码的密文，失败返回 null
     */
    public static String aesEncrypt(String content, String rawAesKey) {
        if (StringUtils.isBlank(content) || StringUtils.isBlank(rawAesKey)) {
            log.warn("AES加密参数为空");
            return null;
        }
        try {
            byte[] keyBytes = rawAesKey.getBytes(CHARSET);
            SecretKeySpec secretKey = new SecretKeySpec(keyBytes, AES_ALGORITHM);
            IvParameterSpec ivSpec = new IvParameterSpec(AES_IV);

            Cipher cipher = Cipher.getInstance(AES_CIPHER);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec);

            byte[] encryptedBytes = cipher.doFinal(content.getBytes(CHARSET));
            String result = Base64.getEncoder().encodeToString(encryptedBytes);
            log.debug("AES加密成功, 原文长度: {}, 密文长度: {}", content.length(), result.length());
            return result;
        } catch (Exception e) {
            log.error("AES加密失败", e);
            return null;
        }
    }

    /**
     * AES解密（支付宝接口内容加密回调使用）
     * <p>
     * 使用 AES/CBC/PKCS5Padding 模式，IV 为 16 个 0。
     * 密钥使用原始字节，无需 Base64 编解码。
     * </p>
     *
     * @param encryptedContent Base64编码的密文
     * @param rawAesKey        原始 AES 密钥（与支付宝开放平台设置一致）
     * @return 解密后的明文字符串，失败返回 null
     */
    public static String aesDecrypt(String encryptedContent, String rawAesKey) {
        if (StringUtils.isBlank(encryptedContent) || StringUtils.isBlank(rawAesKey)) {
            log.warn("AES解密参数为空");
            return null;
        }
        try {
            byte[] keyBytes = rawAesKey.getBytes(CHARSET);
            SecretKeySpec secretKey = new SecretKeySpec(keyBytes, AES_ALGORITHM);
            IvParameterSpec ivSpec = new IvParameterSpec(AES_IV);

            Cipher cipher = Cipher.getInstance(AES_CIPHER);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec);

            byte[] encryptedBytes = Base64.getDecoder().decode(encryptedContent);
            byte[] decryptedBytes = cipher.doFinal(encryptedBytes);

            String result = new String(decryptedBytes, CHARSET);
            log.debug("AES解密成功, 明文长度: {}", result.length());
            return result;
        } catch (Exception e) {
            log.error("AES解密失败", e);
            return null;
        }
    }

    /**
     * 从PKCS8格式加载私钥
     */
    private static PrivateKey getPrivateKeyFromPKCS8(String algorithm, String privateKeyPem) throws Exception {
        String key = privateKeyPem
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replace("-----BEGIN RSA PRIVATE KEY-----", "")
                .replace("-----END RSA PRIVATE KEY-----", "")
                .replaceAll("\\s", "");
        byte[] keyBytes = Base64.getDecoder().decode(key);
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance(algorithm);
        return keyFactory.generatePrivate(keySpec);
    }

    /**
     * 从X509格式加载公钥
     */
    private static PublicKey getPublicKeyFromX509(String algorithm, String publicKeyPem) throws Exception {
        String key = publicKeyPem
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s", "");
        byte[] keyBytes = Base64.getDecoder().decode(key);
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance(algorithm);
        return keyFactory.generatePublic(keySpec);
    }
}
