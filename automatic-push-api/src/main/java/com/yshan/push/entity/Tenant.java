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
 * 租户表
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */

@Data
@TableName("tb_tenant")
@Schema(description = "租户表")
@EqualsAndHashCode(callSuper = true)
public class Tenant extends Model<Tenant> {
    private static final long serialVersionUID = 1L;

    /**
     * 唯一主键
     */
    @TableId
    @Schema(description = "唯一主键")
    private Integer id;

    /**
     * 租户/工作区名称
     */
    @Schema(description = "租户/工作区名称")
    private String tenantName;

    /**
     * 业主用户ID，对应 tb_user_info.id；MVP 一用户一租户
     */
    @Schema(description = "业主用户ID，对应 tb_user_info.id；MVP 一用户一租户")
    private Integer ownerUserId;

    /**
     * 租户时区，用于排期展示与计量周期
     */
    @Schema(description = "租户时区，用于排期展示与计量周期")
    private String timezone;

    /**
     * 界面默认语言，与草稿目标语种分开
     */
    @Schema(description = "界面默认语言，与草稿目标语种分开")
    private String locale;

    /**
     * 状态，0正常1冻结2关闭
     */
    @Schema(description = "状态，0正常1冻结2关闭")
    private Integer status;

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
