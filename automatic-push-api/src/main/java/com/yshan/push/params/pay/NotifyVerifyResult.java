package com.yshan.push.params.pay;

import com.yshan.push.enums.TradeStatusEnum;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * <b>功能说明:
 * </b>
 *
 *         
 */
@Data
public class NotifyVerifyResult implements Serializable {

    private static final long serialVersionUID = 3929565355870158716L;

    /** 支付接口（非空） */
    private String bankChannelCode;

    /** 提交微信/支付宝/云付款平台的商户订单号 */
    private String orderNo;
    private String refundOrderNo;//退款订单号

    private int notifyType; //通知类型1 支付通知，2退款通知
    /**
     * 是否验签通过
     */
    private boolean isVerify;

    /** 银行返回的订单号 */
    private String bankOrderNo;

    /** 支付金额 */
    private BigDecimal payAmount;

    /** 支付状态 */
    private TradeStatusEnum tradeStatusEnum;

    /** 银行支付状态（银行原始支付状态） */
    private String bankStatus;

    /** 银行成功时间（如果不能确定银行成功时间则放空） */
    private LocalDateTime bankSuccessTime;

    /** 银行返回交易流水号 **/
    private String bankTrxNo;

    /** 成功后回写字符串 **/
    private String responseStr;

    /**
     * 是否打款结算
     */
    private boolean isSett = false;

    /**
     * 支付银行回调消息
     */
    public Map<String, Object> responseMap;


}
