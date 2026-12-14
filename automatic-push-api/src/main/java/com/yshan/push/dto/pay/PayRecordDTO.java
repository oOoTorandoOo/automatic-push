package com.yshan.push.dto.pay;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PayRecordDTO implements java.io.Serializable {

//    private Integer id; //string | number;
//    private BigDecimal amount; //number;
//    private Integer status; //number;
//    private String statusText; //string;
//    private String orderNo; //string;
//    private LocalDateTime createTime; //string;

    /**
     * 订单号
     */
    @Schema(description = "订单号")
    private String orderNo;

    /**
     * 用户id
     */
    @Schema(description = "用户id")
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
     * 支付状态:0-订单生成,1-支付中(目前未使用),2-支付成功,3-业务处理完成,
     */
    @Schema(description = "支付状态:0-订单生成,1-支付中(目前未使用),2-支付成功,3-业务处理完成")
    private Integer status;

    /**
     * 订单支付成功时间
     */
    @Schema(description = "订单支付成功时间")
    private LocalDateTime paySuccTime;

    /**
     * 订单创建时间
     */
    @Schema(description = "订单创建时间")
    private LocalDateTime createdTime;

    /**
     * 商品类型: 1会员， 2报告，3信号，4策略, 9资金充值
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
     * 标题
     */
    @Schema(description = "标题")
    private String subject;


}
