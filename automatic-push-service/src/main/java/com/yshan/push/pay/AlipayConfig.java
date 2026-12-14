package com.yshan.push.pay;

import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 支付宝SDK配置
 */
@Slf4j
@Configuration
public class AlipayConfig {

    @Value("${pay.alipay.appId}")
    private String appId;
    @Value("${pay.alipay.privateKey}")
    private String privateKey;
    @Value("${pay.alipay.publicKey}")
    private String alipayPublicKey;
    @Value("${pay.alipay.gatewayUrl:https://openapi.alipay.com/gateway.do}")
    private String gatewayUrl;
    @Value("${pay.alipay.aesKey:}")
    private String aesKey;

    private static final String FORMAT = "json";
    private static final String CHARSET = "utf-8";
    private static final String SIGN_TYPE = "RSA2";

    @Bean
    public AlipayClient alipayClient() {
        DefaultAlipayClient client = new DefaultAlipayClient(
                gatewayUrl,
                appId,
                privateKey,
                FORMAT,
                CHARSET,
                alipayPublicKey,
                SIGN_TYPE
        );
        // 支付宝控制台生成的 AES 密钥本身就是 Base64 文本，SDK 会在内部解码。
        if (aesKey != null && !aesKey.isEmpty()) {
            client.setEncryptKey(aesKey);
            log.info("支付宝SDK已配置AES加密密钥");
        }
        log.info("支付宝SDK初始化完成, appId={}, gatewayUrl={}", appId, gatewayUrl);
        return client;
    }
}
