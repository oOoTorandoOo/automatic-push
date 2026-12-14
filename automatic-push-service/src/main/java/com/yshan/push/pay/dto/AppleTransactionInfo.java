package com.yshan.push.pay.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AppleTransactionInfo {

    @JsonProperty("transaction_id")
    private String transactionId;

    @JsonProperty("original_transaction_id")
    private String originalTransactionId;

    @JsonProperty("product_id")
    private String productId;

    /** 购买时间（毫秒时间戳字符串） */
    @JsonProperty("purchase_date_ms")
    private String purchaseDateMs;

    /** 订阅到期时间（毫秒时间戳字符串） */
    @JsonProperty("expires_date_ms")
    private String expiresDateMs;

    /** cancellation_date 存在则表示已退款 */
    @JsonProperty("cancellation_date_ms")
    private String cancellationDateMs;

    private String type;                   // Auto-Renewable Subscription
}