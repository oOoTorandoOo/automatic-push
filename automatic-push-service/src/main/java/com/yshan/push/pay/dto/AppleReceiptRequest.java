package com.yshan.push.pay.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AppleReceiptRequest {
    @JsonProperty("receipt-data")
    private String receiptData;

    private String password;

    @JsonProperty("exclude-old-transactions")
    private boolean excludeOldTransactions = true;
}