package com.yshan.push.pay.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AppleReceiptResponse {
    /** 0=验证成功, 21007=沙盒凭证发送到生产环境 */
    private Integer status;

    @JsonProperty("latest_receipt_info")
    private List<AppleTransactionInfo> latestReceiptInfo;

    @JsonProperty("receipt")
    private AppleReceiptDTO receipt;  // Apple 返回的 base64 receipt 字符串
}