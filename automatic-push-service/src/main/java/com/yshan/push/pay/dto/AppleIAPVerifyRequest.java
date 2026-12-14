package com.yshan.push.pay.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class AppleIAPVerifyRequest {
    private Integer category; // 1会员， 2报告，3信号，3策略
    private String productId;
    private String receipt; // Apple 返回的 base64 receipt
    private String transactionId; // Apple 事务 ID（去重用）
    private String originalTransactionId;
    private Integer planId;
    private String planCode;
    private String planName;
    /** 0试用 1创作者 2专业 3工作室 */
    private Integer planType;
    private String period; // monthly / quarterly / yearly
    private BigDecimal amount;
    private BigDecimal originalAmount;
    private Double discount;
    private String orderType;
    private String description;
}