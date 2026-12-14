package com.yshan.push.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "发布平台及当前用户绑定状态，不含令牌")
public class ChannelPlatformVO {

    private Integer id;
    private String platformCode;
    private String platformName;
    private String authType;
    private Boolean oauthConfigured;
    private Boolean implemented;
    private Boolean bound;
    private Integer channelAccountId;
    private String platformUsername;
    private String avatarUrl;
    private Integer bindStatus;
    private String bindStatusName;
    private LocalDateTime authorizedTime;
    private String authorizePath;
    private String callbackPath;
}
