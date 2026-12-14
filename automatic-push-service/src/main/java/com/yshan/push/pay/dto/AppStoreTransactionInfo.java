package com.yshan.push.pay.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AppStoreTransactionInfo {
    private String transactionId;
    private String originalTransactionId;
    private String bundleId;
    private String productId;
    private String type;                  // Auto-Renewable Subscription / Consumable 等
    private Long purchaseDate;            // 毫秒时间戳
    private Long expiresDate;             // 毫秒时间戳（订阅到期时间）
    private Long revocationDate;          // 退款时间（有值说明已退款）
    private String revocationReason;
    private String inAppOwnershipType;    // PURCHASED / FAMILY_SHARED

    private String environment;           // Sandbox / Production
    private String webOrderLineItemId;// "2000000143176730",
    private String subscriptionGroupIdentifier;// "22096908",
    private String originalPurchaseDate;// 1779884582000,
    private String quantity;// 1,
    private String signedDate;// 1779887423576,
    private String transactionReason;// "RENEWAL",
    private String storefront;// "CHN",
    private String storefrontId;// "143465",
    private String price;// 199000,
    private String currency;// "CNY",
    private String appTransactionId;// "705571352239438284",
    private String billingPlanType;// "BILLED_UPFRONT"
    
}
