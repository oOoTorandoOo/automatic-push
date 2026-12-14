package com.yshan.push.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import com.yshan.common.core.util.TenantTable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用量事件表
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */

@Data
@TableName("tb_usage_event")
@Schema(description = "用量事件表")
@EqualsAndHashCode(callSuper = true)
public class UsageEvent extends Model<UsageEvent> {
    private static final long serialVersionUID = 1L;

    /**
     * 唯一主键
     */
    @TableId
    @Schema(description = "唯一主键")
    private Integer id;

    /**
     * 租户ID
     */
    @Schema(description = "租户ID")
    private Integer tenantId;

    /**
     * 用户ID
     */
    @Schema(description = "用户ID")
    private Integer userId;

    /**
     * 事件类型，account_bind/publish/ai_generate/source_add
     */
    @Schema(description = "事件类型，account_bind/publish/ai_generate/source_add")
    private String eventType;

    /**
     * 计量数量，默认1
     */
    @Schema(description = "计量数量，默认1")
    private Integer quantity;

    /**
     * 计量账期，格式YYYY-MM，按租户时区归账
     */
    @Schema(description = "计量账期，格式YYYY-MM，按租户时区归账")
    private String periodKey;

    /**
     * 关联对象类型，如 draft/job/source/channel_account
     */
    @Schema(description = "关联对象类型，如 draft/job/source/channel_account")
    private String relatedType;

    /**
     * 关联对象ID
     */
    @Schema(description = "关联对象ID")
    private Integer relatedId;

    /**
     * AI消耗token数，非AI事件为0
     */
    @Schema(description = "AI消耗token数，非AI事件为0")
    private Integer tokenCount;

    /**
     * 预估成本，用于核对套餐是否覆盖模型与平台API费用
     */
    @Schema(description = "预估成本，用于核对套餐是否覆盖模型与平台API费用")
    private BigDecimal costAmount;

    /**
     * 事件发生时间
     */
    @Schema(description = "事件发生时间")
    private LocalDateTime occurTime;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    private LocalDateTime updatedTime;

    /**
     * 删除标识，0未删除1删除
     */
    @Schema(description = "删除标识，0未删除1删除")
    private Integer deleteMark;

    
}
