package com.yshan.push.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "发布任务")
public class PublishJobVO {

    private Integer id;
    private Integer draftId;
    private String title;
    private String body;
    private Integer isPublic;
    private String platformCode;
    private Integer publishType;
    private LocalDateTime scheduledTime;
    private Integer status;
    private String statusName;
    private Integer retryCount;
    private Integer maxRetry;
    private LocalDateTime publishedTime;
    private LocalDateTime createdTime;
    private Boolean canRetry;
    private Boolean allPlatformSuccess;
    private List<PublishPlatformVO> platforms;
}
