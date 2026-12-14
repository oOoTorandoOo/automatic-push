package com.yshan.push.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付订单表
 *
 * @author Liuzl
 * @date 2025-11-02 17:59:09
 */

@Data
@TableName("tb_pay_order")
@Schema(description = "支付订单表")
@EqualsAndHashCode(callSuper = true)
public class PayOrder extends Model<PayOrder> {
    private static final long serialVersionUID = 1L;

    /**
     * 主键ID
     */
    @TableId
    @Schema(description = "主键ID")
    private Long id;

    /**
     * 订单号
     */
    @Schema(description = "订单号")
    private String orderNo;

    /**
     * 租户id
     */
    @Schema(description = "租户id")
    private Integer tenantId;
    /**
     * 用户id
     */
    @Schema(description = "用户id")
    private Long userId;

    //产品套餐id
    private Integer goodsId;

    /**
     * 商品编码
     */
    @Schema(description = "商品编码")
    private String goodsCode;
    /**
     * 商品名称
     */
    @Schema(description = "商品名称")
    private String goodsName;

    /**
     * 套餐周期
     */
    private String period;

    /**
     * 支付金额
     */
    @Schema(description = "支付金额")
    private BigDecimal amount;

    @Schema(description = "是否退订")
    private Integer unsubscribe;


    @Schema(description = "是否退款")
    private Integer isRefund;
    @Schema(description = "退款金额")
    private BigDecimal refundAmount;
    @Schema(description = "退订成功时间")
    private LocalDateTime refundSuccessTime;

    /**
     * 是否首次购买
     */
    @Schema(description = "是否首次购买")
    private Integer isFirst;

    /**
     * 支付状态:0-订单生成,1-支付中(目前未使用),2-支付成功,3-业务处理完成,
     */
    @Schema(description = "支付状态:0-订单生成,1-支付中(目前未使用),2-支付成功,3-业务处理完成")
    private Integer status;

    /**
     * 支订单类型: 1新购, 2续费, 3增购补差价
     */
    @Schema(description = "支订单类型")
    private Integer orderType;

    /**
     * 订单支付成功时间
     */
    @Schema(description = "订单支付成功时间")
    private LocalDateTime paySuccTime;

    /**
     * 商品类型: 1会员， 2报告，3信号，3策略
     */
    @Schema(description = "商品类型")
    private Integer category;
    /**
     * 其他业务订单号
     */
    @Schema(description = "其他业务订单号")
    private String transactionId;

    /**
     * 渠道编号，wechat, alipay
     */
    @Schema(description = "渠道编号，wechat, alipay")
    private String channelCode;

    /**
     * 客户端类型，h5，app, 小程序等
     */
    @Schema(description = "客户端类型，h5，app, 小程序等")
    private String clientType;

    /**
     * 币种
     */
    @Schema(description = "币种")
    private String currency;

    /**
     * 客户端IP
     */
    @Schema(description = "客户端IP")
    private String clientIp;

    /**
     * 设备信息
     */
    @Schema(description = "设备信息")
    private String device;

    /**
     * 标题
     */
    @Schema(description = "标题")
    private String subject;

    /**
     * 内容
     */
    @Schema(description = "内容")
    private String body;

    /**
     * 附加信息
     */
    @Schema(description = "附加信息")
    private String extra;

    /**
     * 渠道商户号
     */
    @Schema(description = "渠道商户号")
    private String channelMchId;

    /**
     * 渠道订单号
     */
    @Schema(description = "渠道订单号")
    private String channelOrderNo;

    /**
     * 错误码
     */
    @Schema(description = "错误码")
    private String errCode;

    /**
     * 错误信息
     */
    @Schema(description = "错误信息")
    private String errMsg;

    /**
     * 通知URL
     */
    @Schema(description = "通知URL")
    private String notifyUrl;

    /**
     * 通知次数
     */
    @Schema(description = "通知次数")
    private Integer notifyCount;

    /**
     * 最后一次通知时间
     */
    @Schema(description = "最后一次通知时间")
    private LocalDateTime lastNotifyTime;

    /**
     * 订单失效时间
     */
    @Schema(description = "订单失效时间")
    private LocalDateTime expireTime;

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
     * 删除标识;删除标识，0未删除1删除
     */
    @Schema(description = "删除标识;删除标识，0未删除1删除")
    private Integer deleteMark;

    
}
