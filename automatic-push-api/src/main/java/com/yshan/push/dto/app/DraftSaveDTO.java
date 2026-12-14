package com.yshan.push.dto.app;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "保存或润色草稿")
public class DraftSaveDTO {

    @Schema(description = "标题")
    private String title;

    @Schema(description = "正文")
    private String body;

    @Schema(description = "是否公开，未传则编辑时保留原值")
    private Integer isPublic;

    @Schema(description = "目标语种")
    private String targetLang;

    @Schema(description = "人设/口吻")
    private String persona;
}
