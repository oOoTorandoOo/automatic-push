package com.yshan.push.dto.app;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 绑定用户自己的 AI 提供商密钥。只写入，不回显明文。
 */
@Data
@Schema(description = "绑定用户自己的 AI API Key")
public class AiBindDTO {

    @Schema(description = "提供商编码，如 deepseek、openai、gemini、grok、claude")
    private String modelCode;

    @Schema(description = "用户自己的 API Key")
    private String apiKey;
}
