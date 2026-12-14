package com.yshan.push.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "发布任务的平台结果")
public class PublishPlatformVO {

    private Integer id;
    private String platformCode;
    private Integer channelAccountId;
    private String platformUsername;
    private Integer status;
    private String statusName;
    private String lastErrorMsg;
    private LocalDateTime publishedTime;
    private String platformPostId;
    private String platformPostUrl;
}
