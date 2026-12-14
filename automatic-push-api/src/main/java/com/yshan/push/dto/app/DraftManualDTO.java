package com.yshan.push.dto.app;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "手动向作品池添加条目，标题和正文不能同时为空")
public class DraftManualDTO {

    @Schema(description = "关联素材ID，自有内容可不传或传0")
    private Integer assetsId;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "正文")
    private String body;

    @Schema(description = "是否公开，未传时按1处理")
    private Integer isPublic;

    @Schema(description = "目标语种")
    private String targetLang;

    @Schema(description = "人设/口吻")
    private String persona;
}
