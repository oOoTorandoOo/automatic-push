package com.yshan.push.dto.sms;

import lombok.Data;

@Data
public class SmsCLSendResponse {

    private String code;
    private String failNum;
    private String successNum;
    private String msgId;
    private String time;
    private String errorMsg;

}
