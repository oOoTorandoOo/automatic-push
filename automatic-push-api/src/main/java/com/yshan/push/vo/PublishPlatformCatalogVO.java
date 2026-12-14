package com.yshan.push.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "发布平台目录及当前用户绑定状态，不含令牌")
public class PublishPlatformCatalogVO {

    @Schema(description = "前端预置编码，小写：x/instagram/toutiao/douyin/xiaohongshu")
    private String code;
    private String name;
    private String platformCode;
    private String platformName;
    private Boolean oauthConfigured;
    private Boolean bound;
    private Integer channelAccountId;
    private String platformUserId;//平台用户id
    private String platformNickname;//平台用户展示名
    private String platformUsername;
    private String avatarUrl;
    private Integer bindStatus;
    private String bindStatusName;
    private LocalDateTime authorizedTime;
    private String authUrlPath;
    private String callbackPath;
}
