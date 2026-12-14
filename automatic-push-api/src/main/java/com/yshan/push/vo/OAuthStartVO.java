package com.yshan.push.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "启动官方授权，返回授权 URL")
public class OAuthStartVO {

    private String platformCode;
    @Schema(description = "官方授权 URL，前端跳转此地址")
    private String authUrl;
    private String authorizeUrl;
    private String callbackUrl;
    private String state;
}
