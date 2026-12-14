package com.yshan.push.params.pay;

import lombok.Data;

@Data
public class WechantPayParam implements java.io.Serializable {
    private String appId; // 公众号appId
    private String redirectUri; // 授权回调地址
    private String state; // 重定向后会带上state参数，开发者可以填写a-zA-Z0-9的参数值
    private String code; // 微信授权code

}
