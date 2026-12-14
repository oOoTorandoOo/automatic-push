package com.yshan.push.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "当前用户 AI 配置，不含完整密钥")
public class AiConfigVO {

    @Schema(description = "用户是否已保存过选型；未保存时为 false，不等于平台推荐 DeepSeek")
    private Boolean configured;

    @Schema(description = "deepseek|grok|openai|gemini，未配置时为空")
    private String provider;

    @Schema(description = "platform 或 user，未配置时为空")
    private String keySource;

    @Schema(description = "已存用户 Key 的掩码，例如 ****abcd；未配置用户 Key 时为空")
    private String keyMasked;

    @Schema(description = "平台推荐模型，仅展示，不等于已配置")
    private String recommendedProvider;
}
