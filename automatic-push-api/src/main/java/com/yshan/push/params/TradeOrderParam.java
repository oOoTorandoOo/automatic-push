package com.yshan.push.params;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class TradeOrderParam {

    private String openId; //  微信h5支付必传
    private Integer category; //  1会员， 2报告，3信号，4策略，9充值
    private String payType; // 'WECHAT' | 'ALIPAY' | 'APPLE_IAP'
    private String clientType; // 'miniprogram' | 'h5' | 'app' | 'ios' | 'android' | 'pc'
    private String payCode; // JSAPI-微信小程序支付 MWEB-微信H5支付 APP-微信APP支付 alipay_app-支付宝APP支付 alipay_jsapi-支付宝JS支付 alipay_h5-支付宝H5支付
    private String planCode;
    private String planName; // tier.name,
    private Integer planType; // 创作者 为1，专业为2，工作室3
    private String period;
    private BigDecimal amount; // amount,
    private String originalAmount; // getPriceByPeriod(tier),
    private String discount; // hasPromotion.value ? promotionConfig.value.discount ; // 1,
    // 可以添加更多参数
    private String orderType; // "MEMBERSHIP_SUBSCRIBE", // 订单类型
    private String description; // `订阅${tier.name}-${getPeriodText()}付`,

    private LocalDateTime expireDate;//订阅过期时间

    private String successRedirect; // 支付成功后前端跳转的url
}
