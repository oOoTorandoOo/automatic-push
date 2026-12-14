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
 * 订阅表
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */

@Data
@TableName("tb_user_subscription")
@Schema(description = "订阅表")
@EqualsAndHashCode(callSuper = true)
public class UserSubscription extends Model<UserSubscription> {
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
     * 套餐ID
     */
    @Schema(description = "套餐ID")
    private Integer planId;

    /**
     * 状态，0试用中1已生效2已过期3已取消4已暂停
     */
    @Schema(description = "状态，0试用中1已生效2已过期3已取消4已暂停")
    private Integer status;

    /**
     * 生效开始时间
     */
    @Schema(description = "生效开始时间")
    private LocalDateTime startTime;

    /**
     * 到期时间，试用必须有明确截止点
     */
    @Schema(description = "到期时间，试用必须有明确截止点")
    private LocalDateTime endTime;

    /**
     * 是否自动续费，0否1是；MVP 先走预付月卡/年卡，默认关闭
     */
    @Schema(description = "是否自动续费，0否1是；MVP 先走预付月卡/年卡，默认关闭")
    private Integer autoRenew;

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
