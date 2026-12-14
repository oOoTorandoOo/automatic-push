package com.yshan.push.dto.app;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "保存用户 AI 模型选型")
public class UserAiPreferenceDTO {

    @Schema(description = "模型ID，与 modelCode 至少传一个")
    private Integer modelId;

    @Schema(description = "模型编码，如 deepseek")
    private String modelCode;

    @Schema(description = "是否使用自己的 API Key，0否1是")
    private Integer useOwnKey;

    @Schema(description = "用户自己的 API Key，不传或空则保留已保存的密文；不会回显明文")
    private String apiKey;
}
