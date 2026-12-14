package com.yshan.push.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "发布预览，只读展示，不真正发布")
public class PublishPreviewVO {

    private Integer jobId;
    private Integer draftId;
    private String title;
    private String body;
    private Integer isPublic;
    private Integer publishType;
    private LocalDateTime scheduledTime;
    private String contentSnapshot;
    private List<PublishPlatformVO> platforms;
}
