package com.yshan.push.dto.app;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "将已确认草稿提交到发布队列")
public class PublishSubmitDTO {

    @Schema(description = "草稿ID", required = true)
    private Integer draftId;

    @Schema(description = "发布方式，1立即2定时，默认1")
    private Integer publishType;

    @Schema(description = "计划发布时间，定时发布必填")
    private LocalDateTime scheduledTime;

    @Schema(description = "是否公开，未传时按1处理并回写草稿")
    private Integer isPublic;

    @Schema(description = "提交前可覆盖的标题")
    private String title;

    @Schema(description = "提交前可覆盖的正文")
    private String body;

    @Schema(description = "目标绑定账号ID列表，空则使用当前用户全部正常绑定")
    private List<Integer> channelAccountIds;
}
