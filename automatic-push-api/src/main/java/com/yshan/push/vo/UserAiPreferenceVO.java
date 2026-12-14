package com.yshan.push.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "当前用户 AI 选型，密钥仅掩码")
public class UserAiPreferenceVO {

    @Schema(description = "是否已保存选型")
    private Boolean selected;
    private Integer modelId;
    private String modelCode;
    private String modelName;
    @Schema(description = "是否使用自己的 API Key")
    private Boolean useOwnKey;
    @Schema(description = "用户 Key 掩码，例如 ****abcd；未配置则为空")
    private String apiKeyMasked;
    @Schema(description = "用户是否已保存自有 Key")
    private Boolean userKeyConfigured;
    @Schema(description = "平台推荐默认模型编码，仅作展示，不等于已选型")
    private String recommendedModelCode;
}
