package com.yshan.push.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "作品池/创作草稿")
public class DraftVO {

    private Integer id;
    private Integer assetsId;
    private String title;
    private String body;
    @Schema(description = "0已生成 1已润色 2已确认 3已排期 4已发布 5已取消")
    private Integer status;
    private String statusName;
    private Integer isPublic;
    private String targetLang;
    private String persona;
    private String aiPromptSummary;
    private String aiModel;
    private Integer confirmedBy;
    private LocalDateTime confirmedTime;
    private Integer createdBy;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    @Schema(description = "正文仍为空时为未生成")
    private Boolean generated;
    private String sourceTitle;
    private String sourceUrl;
}
