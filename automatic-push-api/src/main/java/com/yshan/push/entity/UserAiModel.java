package com.yshan.push.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 用户与AI模型关系表
 */
@Data
@TableName("tb_user_ai_model")
@Schema(description = "用户与AI模型关系表")
@EqualsAndHashCode(callSuper = true)
public class UserAiModel extends Model<UserAiModel> {
    private static final long serialVersionUID = 1L;

    @TableId
    @Schema(description = "唯一主键")
    private Integer id;
    @Schema(description = "租户ID")
    private Integer tenantId;
    @Schema(description = "用户ID")
    private Integer userId;
    @Schema(description = "选用的模型ID")
    private Integer modelId;
    @Schema(description = "模型编码")
    private String modelCode;
    @Schema(description = "0使用平台Key 1使用用户自己的Key")
    private Integer useOwnKey;
    @Schema(description = "用户自己的 API key 密文")
    private String apiKeyEnc;
    @Schema(description = "0当前选用1非当前")
    private Integer status;
    @Schema(description = "创建人用户ID")
    private Integer createdBy;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    private Integer deleteMark;
}
