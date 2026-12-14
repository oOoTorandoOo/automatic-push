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
 * 订单表
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */

@Data
@TableName("tb_order")
@Schema(description = "订单表")
@EqualsAndHashCode(callSuper = true)
public class Order extends Model<Order> {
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
     * 购买的套餐ID
     */
    @Schema(description = "购买的套餐ID")
    private Integer planId;

    /**
     * 关联订阅ID，支付成功后回写，未支付为0
     */
    @Schema(description = "关联订阅ID，支付成功后回写，未支付为0")
    private Integer subscriptionId;

    /**
     * 订单号
     */
    @Schema(description = "订单号")
    private String orderNo;

    /**
     * 应付金额
     */
    @Schema(description = "应付金额")
    private BigDecimal amount;

    /**
     * 币种
     */
    @Schema(description = "币种")
    private String currency;

    /**
     * 第三方支付流水号(微信/支付宝)
     */
    @Schema(description = "第三方支付流水号(微信/支付宝)")
    private String transactionId;

    /**
     * 渠道订单号
     */
    @Schema(description = "渠道订单号")
    private String channelOrderNo;

    /**
     * 支付渠道，1微信支付2支付宝；MVP 只落地其中一种
     */
    @Schema(description = "支付渠道，1微信支付2支付宝；MVP 只落地其中一种")
    private Integer payChannel;

    /**
     * 客户端类型，h5，app, 小程序等
     */
    @Schema(description = "客户端类型，h5，app, 小程序等")
    private String clientType;

    /**
     * 支付状态，0待支付1已支付2已关闭3已退款
     */
    @Schema(description = "支付状态，0待支付1已支付2已关闭3已退款")
    private Integer payStatus;

    /**
     * 支付成功时间
     */
    @Schema(description = "支付成功时间")
    private LocalDateTime paidSuccTime;

    /**
     * 本订单覆盖的权益开始时间
     */
    @Schema(description = "本订单覆盖的权益开始时间")
    private LocalDateTime periodStart;

    /**
     * 本订单覆盖的权益结束时间
     */
    @Schema(description = "本订单覆盖的权益结束时间")
    private LocalDateTime periodEnd;

    /**
     * 订单失效时间
     */
    @Schema(description = "订单失效时间")
    private LocalDateTime expireTime;

    /**
     * 附加信息
     */
    @Schema(description = "附加信息")
    private String extra;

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
