package com.yshan.push.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "平台支持的 AI 模型，不含完整密钥")
public class AiModelVO {

    private Integer id;
    private String modelCode;
    private String modelName;
    private String provider;
    private String apiUrl;
    private String modelId;
    @Schema(description = "是否平台推荐默认")
    private Boolean recommended;
    @Schema(description = "官方 API 是否已对接")
    private Boolean implemented;
    @Schema(description = "平台侧 Key 是否已配置（不回传密钥）")
    private Boolean platformKeyConfigured;
    @Schema(description = "当前用户是否已绑定该提供商的自有 Key")
    private Boolean userKeyConfigured;
    @Schema(description = "自有 Key 遮罩，只保留末四位")
    private String keyMasked;
    private Integer sortOrder;
    private String remark;
}
