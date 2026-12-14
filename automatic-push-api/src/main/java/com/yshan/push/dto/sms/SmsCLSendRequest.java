package com.yshan.push.dto.sms;

import lombok.Data;

/**
 * 创蓝短信发送请求实体
 */
@Data
public class SmsCLSendRequest {
    private String account;
    private String password;
    private String nonce;
    private String phoneNumbers;
    private String timestamp;
    private String report;
    private String templateId;
    private String templateParamJson;
//    private String content;

//    public SmsSendRequest(String account, String password, String content, String phone, String report) {
//        this.account = account;
//        this.password = password;
//        this.content = content;
//        this.phone = phone;
//        this.report = report;
//    }
}

