package com.yshan.push.dto.app;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "根据源素材生成草稿正文")
public class DraftGenerateDTO {

    @Schema(description = "AI 提供商编码，对应 tb_ai_model.model_code")
    private String modelCode;

    @Schema(description = "风格：humor|news|discuss|roast|custom，或中文 幽默/新闻/讨论/吐槽（兼容 幼默）")
    private String promptStyle;

    @Schema(description = "用户自定义提示词，promptStyle=custom 时作为主要风格说明")
    private String prompt;

    @Schema(description = "可选人设")
    private String persona;

    @Schema(description = "兼容旧字段，等同 promptStyle；前端请传 promptStyle")
    private String stylePrompt;

    @Schema(description = "兼容旧字段，等同 prompt；前端请传 prompt")
    private String customPrompt;

    public String effectiveStyle() {
        if (promptStyle != null && promptStyle.trim().length() > 0) {
            return promptStyle;
        }
        return stylePrompt;
    }

    public String effectivePrompt() {
        if (prompt != null && prompt.trim().length() > 0) {
            return prompt;
        }
        return customPrompt;
    }
}
