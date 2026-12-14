package com.yshan.push.pay.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.yshan.trading.dto.pay.apple.AppleTransactionInfo;
import lombok.Data;

import java.util.List;

@Data
public class AppleReceiptDTO {

    private String applicationVersion; // "101",
    private String bundleId; // "net.yshan.signalhive",
    private String receiptType; // "ProductionSandbox",
    private String requestDateMs; // "1779694761579",
    private Integer adamId; // 0,
    @JsonProperty("in_app")
    private List<AppleTransactionInfo> inApp;

//    private Integer app_item_id; // 0,
//    private Integer download_id; // 0,
//    private Integer version_external_identifier; // 0,
//    private String receipt_creation_date; // "2026-05-25 07:38:43 Etc/GMT",
//    private String receipt_creation_date_ms; // "1779694723000",
//    private String receipt_creation_date_pst; // "2026-05-25 00:38:43 America/Los_Angeles",
//    private String request_date; // "2026-05-25 07:39:21 Etc/GMT",
//    private String request_date_pst; // "2026-05-25 00:39:21 America/Los_Angeles",
//    private String original_purchase_date; // "2013-08-01 07:00:00 Etc/GMT",
//    private String original_purchase_date_ms; // "1375340400000",
//    private String original_purchase_date_pst; // "2013-08-01 00:00:00 America/Los_Angeles",
//    private String original_application_version; // "1.0",

}
