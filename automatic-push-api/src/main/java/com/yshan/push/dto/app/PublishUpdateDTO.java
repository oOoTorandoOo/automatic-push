package com.yshan.push.dto.app;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "发布详情编辑：标题、正文、是否公开、定时时间")
public class PublishUpdateDTO {

    @Schema(description = "标题")
    private String title;

    @Schema(description = "正文")
    private String body;

    @Schema(description = "是否公开，未传时保留原值")
    private Integer isPublic;

    @Schema(description = "计划发布时间")
    private LocalDateTime scheduledTime;

    @Schema(description = "发布方式，1立即2定时")
    private Integer publishType;

    @Schema(description = "立即发送时的目标绑定账号，保存修改时忽略")
    private List<Integer> channelAccountIds;
}
