package com.yshan.push.params.pay;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 支付基础类
 */
@Data
public class BasePayPreParamEntity {

	/** 支付接口（非空） */
	private String bankChannelCode;

	/** 银行订单号 */
	private String bankOrderNo;

	/** 平台支付流水号 */
	private String paymentTrxNo;

	/** 交易金额 **/
	private BigDecimal payAmount;

	/** 币种 */
	private Integer currency;

	/** 商品名称 */
	private String productName;

	/** 下单日期 */
	private LocalDateTime orderDate;

	/** 客户IP */
	private String payerIp;

	/** 商户编号 */
	private String merchantNo;

	/** 商户名称 */
	private String merchantName;

}
