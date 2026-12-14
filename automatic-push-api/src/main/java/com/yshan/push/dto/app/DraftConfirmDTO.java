package com.yshan.push.dto.app;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "确认草稿，写入确认人与确认时间后才可进入发布队列")
public class DraftConfirmDTO {

    @Schema(description = "确认前可同时提交的标题")
    private String title;

    @Schema(description = "确认前可同时提交的正文")
    private String body;

    @Schema(description = "是否公开，未传时按1处理")
    private Integer isPublic;
}
