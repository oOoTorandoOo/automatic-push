package com.yshan.push.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 平台支持的AI模型枚举表
 */
@Data
@TableName("tb_ai_model")
@Schema(description = "平台支持的AI模型枚举表")
@EqualsAndHashCode(callSuper = true)
public class AiModel extends Model<AiModel> {
    private static final long serialVersionUID = 1L;

    @TableId
    @Schema(description = "唯一主键")
    private Integer id;
    @Schema(description = "租户ID，平台级为0")
    private Integer tenantId;
    @Schema(description = "模型编码")
    private String modelCode;
    @Schema(description = "展示名称")
    private String modelName;
    @Schema(description = "厂商编码")
    private String provider;
    @Schema(description = "官方 API 地址")
    private String apiUrl;
    @Schema(description = "平台 API key 密文")
    private String apiKeyEnc;
    @Schema(description = "调用时的模型名称")
    private String modelId;
    @Schema(description = "是否需要代理，1是0否")
    private Integer isProxy;
    @Schema(description = "是否平台推荐默认，1是0否")
    private Integer isDefault;
    @Schema(description = "对接状态，0已对接1尚未对接")
    private Integer implStatus;
    @Schema(description = "排序")
    private Integer sortOrder;
    @Schema(description = "状态，0启用1停用")
    private Integer status;
    @Schema(description = "备注")
    private String remark;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    private Integer deleteMark;
}
