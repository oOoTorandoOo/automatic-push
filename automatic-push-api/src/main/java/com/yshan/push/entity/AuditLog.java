package com.yshan.push.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import com.yshan.common.core.util.TenantTable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 审计日志表
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */

@Data
@TableName("tb_audit_log")
@Schema(description = "审计日志表")
@EqualsAndHashCode(callSuper = true)
public class AuditLog extends Model<AuditLog> {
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
     * 操作用户ID
     */
    @Schema(description = "操作用户ID")
    private Integer userId;

    /**
     * 动作类型，如 bind_account/confirm_draft/pay_callback/admin_ban
     */
    @Schema(description = "动作类型，如 bind_account/confirm_draft/pay_callback/admin_ban")
    private String actionType;

    /**
     * 对象类型
     */
    @Schema(description = "对象类型")
    private String targetType;

    /**
     * 对象ID
     */
    @Schema(description = "对象ID")
    private Integer targetId;

    /**
     * 操作IP
     */
    @Schema(description = "操作IP")
    private String ip;

    /**
     * 操作摘要，禁止写入令牌或密钥
     */
    @Schema(description = "操作摘要，禁止写入令牌或密钥")
    private String detail;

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
