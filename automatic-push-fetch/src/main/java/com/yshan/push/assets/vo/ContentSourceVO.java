package com.yshan.push.assets.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "选品源过滤项")
public class ContentSourceVO {

    private Integer sourceId;
    private String sourceName;
    private Integer sourceType;
    private String sourceUrl;
    @Schema(description = "是否系统公开源")
    private Boolean systemSource;
}
