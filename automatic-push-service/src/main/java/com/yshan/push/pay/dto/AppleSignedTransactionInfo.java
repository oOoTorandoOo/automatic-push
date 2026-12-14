package com.yshan.push.pay.dto;

import lombok.Data;

@Data
public class AppleSignedTransactionInfo {
    
    private String inAppOwnershipType; //"PURCHASED",
    private Long purchaseDate; //1779724784000,
    private Integer quantity; //1,
    private String productId; //"com.signalhive.svip_monthly",
    private String webOrderLineItemId; //"2000000142880262",
    private String bundleId; //"net.yshan.signalhive",
    private String storefrontId; //"143465",
    private Long expiresDate; //1779725084000,
    private String offerPeriod; //"P6M",
    private String type; //"Auto-Renewable Subscription",
    private String transactionId; //"2000001176736614",
    private String transactionReason; //"PURCHASE",
    private String offerDiscountType; //"PAY_AS_YOU_GO",
    private String billingPlanType; //"BILLED_UPFRONT",
    private String subscriptionGroupIdentifier; //"22096908",
    private Integer offerType; //1,
    private String environment; //"Sandbox",
    private String originalTransactionId; //"2000001176728648",
    private Integer price; //99000,
    private Long signedDate; //1779724785435,
    private String currency; //"CNY",
    private String appTransactionId; //"705560145417858289",
    private Long originalPurchaseDate; //1779722965000,
    private String storefront; //"CHN"
    
}
