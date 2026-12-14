package com.yshan.push.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "平台绑定，不含令牌")
public class ChannelBindingVO {

    private Integer id;
    private String platformCode;
    private String platformUserId;
    private String platformUsername;
    private String avatarUrl;
    private String authType;
    private LocalDateTime tokenExpireTime;
    private LocalDateTime authorizedTime;
    private Integer status;
    private String statusName;
}
