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
 * 套餐表
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */

@Data
@TableName("tb_plan")
@Schema(description = "套餐表")
@EqualsAndHashCode(callSuper = true)
public class Plan extends Model<Plan> {
    private static final long serialVersionUID = 1L;

    /**
     * 唯一主键
     */
    @TableId
    @Schema(description = "唯一主键")
    private Integer id;

    /**
     * 套餐编码
     */
    @Schema(description = "套餐编码")
    private String planCode;

    /**
     * 套餐名称
     */
    @Schema(description = "套餐名称")
    private String planName;

    /**
     * 套餐类型，0试用1付费
     */
    @Schema(description = "套餐类型，0试用1创作者，2专业，3工作室")
    private Integer planType;

    /**
     * 周期类型，0按天1按月2按年
     */
    @Schema(description = "周期类型，0按天1按月2按年")
    private Integer periodType;

    /**
     * 周期长度，与周期类型配合，如试用7天则类型0且值为7
     */
    @Schema(description = "周期长度，与周期类型配合，如试用7天则类型0且值为7")
    private Integer periodValue;

    /**
     * 可绑定平台账号数配额
     */
    @Schema(description = "可绑定平台账号数配额")
    private Integer quotaAccount;

    /**
     * 每月可发布条数配额
     */
    @Schema(description = "每月可发布条数配额")
    private Integer quotaPublishMonth;

    /**
     * 每月AI生成次数配额
     */
    @Schema(description = "每月AI生成次数配额")
    private Integer quotaAiMonth;

    /**
     * 可订阅内容源数配额
     */
    @Schema(description = "可订阅内容源数配额")
    private Integer quotaSource;

    /**
     * 售价，价格由运营配置，本表不预设业务定价
     */
    @Schema(description = "售价，价格由运营配置，本表不预设业务定价")
    private BigDecimal priceAmount;
    /**
     * 折扣，默认1没有折扣，0.8八折
     */
    @Schema(description = "折扣")
    private BigDecimal discount;
    /**
     * 优惠价格
     */
    @Schema(description = "优惠价格")
    private BigDecimal discountPrice;

    /**
     * 苹果支付code
     */
    @Schema(description = "苹果支付code")
    private String ipaCode;

    /**
     * 套餐说明内容，json格式
     */
    @Schema(description = "套餐说明内容，json格式")
    private String content;

    /**
     * 币种
     */
    @Schema(description = "币种")
    private String currency;

    /**
     * 排序，值小靠前
     */
    @Schema(description = "排序，值小靠前")
    private Integer sortOrder;

    /**
     * 状态，0启用1停用
     */
    @Schema(description = "状态，0启用1停用")
    private Integer status;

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
