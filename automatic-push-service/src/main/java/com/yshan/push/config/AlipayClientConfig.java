//package com.yshan.push.config;
//
//import com.alipay.api.AlipayApiException;
//import com.alipay.api.AlipayClient;
//import com.alipay.api.AlipayConfig;
//import com.alipay.api.DefaultAlipayClient;
//import org.apache.commons.lang3.StringUtils;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
///**
// * 注册支付宝开放平台客户端。
// * 网关、签名算法有默认值；应用私钥和支付宝公钥必须在配置中提供。
// */
//@Configuration
//public class AlipayClientConfig {
//
//    private static final String DEFAULT_GATEWAY = "https://openapi.alipay.com/gateway.do";
//    private static final String FORMAT = "json";
//    private static final String CHARSET = "utf-8";
//    private static final String SIGN_TYPE = "RSA2";
//    private static final String ENCRYPT_TYPE = "AES";
//
//    /**
//     * 创建官方 SDK 客户端，供下单与验签使用。
//     * 配置了 aesKey 时同时开启接口内容加密。
//     */
//    @Bean
//    public AlipayClient alipayClient(
//            @Value("${pay.alipay.gateway:" + DEFAULT_GATEWAY + "}") String gateway,
//            @Value("${pay.alipay.appId}") String appId,
//            @Value("${pay.alipay.privateKey}") String privateKey,
//            @Value("${pay.alipay.publicKey}") String alipayPublicKey,
//            @Value("${pay.alipay.aesKey:}") String aesKey) throws AlipayApiException {
//        AlipayConfig alipayConfig = new AlipayConfig();
//        alipayConfig.setServerUrl(gateway);
//        alipayConfig.setAppId(appId);
//        alipayConfig.setPrivateKey(privateKey);
//        alipayConfig.setFormat(FORMAT);
//        alipayConfig.setCharset(CHARSET);
//        alipayConfig.setAlipayPublicKey(alipayPublicKey);
//        alipayConfig.setSignType(SIGN_TYPE);
//        if (StringUtils.isNotBlank(aesKey)) {
//            alipayConfig.setEncryptKey(aesKey);
//            alipayConfig.setEncryptType(ENCRYPT_TYPE);
//        }
//        return new DefaultAlipayClient(alipayConfig);
//    }
//}
