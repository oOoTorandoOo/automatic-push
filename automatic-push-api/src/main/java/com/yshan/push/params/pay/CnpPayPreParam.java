package com.yshan.push.params.pay;

import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * <b>功能说明:通道预支付请求参数 </b>
 *
 * @author Peter 
 */
@Data
public class CnpPayPreParam extends BasePayPreParamEntity implements Serializable {

    private static final long serialVersionUID = -3692177355278901753L;

    /**
     * 支付订单号
     **/
    private String tradeOrderNo;

    /**
     * 客户端类型：app（app）、h5 (h5浏览器)、wechat（微信浏览器）、pc
     **/
    private String clientType;

    /**
     * 微信公众号appId
     **/
    private String appId;
    /**
     * 微信商户号 ID
     **/
    private String mchId;

    /**
     * 微信公众号个人openid
     **/
    private String openId;

    /**
     * 商户银行通道附属信息
     **/
    private String bankDesc;

    /**
     * 银行分配子商户号
     **/
    private String subMerchantNo;

    /**
     * 银行分配子商户paykey
     **/
    private String subMerchantPayKey;

    /**
     * 是否分账
     */
    private String profitSharing;

    /**
     * 支付成功后返回的前端页面
     */
    private String frontBackUrl;

    /**
     * 后台通知url
     */
    private String callbackNotifyUrl;

    /**
     * 支付中断后返回的前端页面
     */
    private String payStopFrontBackUrl;

    /**
     * 接口请求地址
     */
    private String requestUrl;
    /**
     * 其他支付所需的参数
     */
    private Map<String, Object> otherMap;

}
