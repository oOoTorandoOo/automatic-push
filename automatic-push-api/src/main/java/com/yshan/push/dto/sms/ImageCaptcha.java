package com.yshan.push.dto.sms;

import lombok.Data;

@Data
public class ImageCaptcha {
    private String code;
    private String randomStr;
    private String mobile;

}
