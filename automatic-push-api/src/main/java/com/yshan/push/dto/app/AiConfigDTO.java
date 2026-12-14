package com.yshan.push.dto.app;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "保存当前用户 AI 配置")
public class AiConfigDTO {

    @Schema(description = "模型提供方：deepseek|grok|openai|gemini")
    private String provider;

    @Schema(description = "platform=使用平台 Key；user=使用用户自己的 Key")
    private String keySource;

    @Schema(description = "仅 keySource=user 时传入，只写不读")
    private String apiKey;
}
