package com.yshan.push.pay;

import com.alibaba.fastjson.JSONObject;
import com.yshan.push.enums.TradeStatusEnum;
import com.yshan.push.params.pay.*;
import com.yshan.push.utils.StringUtil;
import com.yshan.push.utils.UrlUtils;
import com.yshan.push.utils.WxCommonUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * 微信服务商工具类
 */
@Slf4j
@Service
public class WechatPayService {
    
    @Value("${pay.wechat.requestUrl}")
    private String tradeRequestUrl;
    @Value("${pay.wechat.mechSecret}")
    private String merchantSecret;


    /**
     * 微信小程序支付
     *
     * @param cnpPayPreParam  支付请求参数
     * @return 小程序统一下单结果
     */
    public CnpPayPreResult appletPay(final CnpPayPreParam cnpPayPreParam) {
        String appid = cnpPayPreParam.getAppId();
        String mch_id = cnpPayPreParam.getMchId();
        String sub_appid = cnpPayPreParam.getSubMerchantPayKey();
        String sub_mch_id = cnpPayPreParam.getSubMerchantNo();
        String nonce_str = WxCommonUtil.createNonceStr();
        String sign_type = "MD5";
        String body = cnpPayPreParam.getProductName();
        String out_trade_no = cnpPayPreParam.getBankOrderNo();
        String fee_type = "CNY";
        String total_fee = new DecimalFormat("#0").format(cnpPayPreParam.getPayAmount().multiply(BigDecimal.valueOf(100L)));
        String spbill_create_ip = "127.0.0.1";
        if (StringUtil.isNotNull(cnpPayPreParam.getPayerIp())) {
            spbill_create_ip = cnpPayPreParam.getPayerIp();
        }
        String notify_url = cnpPayPreParam.getCallbackNotifyUrl();
        String trade_type = "JSAPI";
        String sub_openid = cnpPayPreParam.getOpenId();

        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("appid", appid);
        paramMap.put("mch_id", mch_id);
        paramMap.put("sub_appid", sub_appid);
        paramMap.put("sub_mch_id", sub_mch_id);
        paramMap.put("nonce_str", nonce_str);
        paramMap.put("sign_type", sign_type);
        paramMap.put("body", body);
        paramMap.put("out_trade_no", out_trade_no);
        paramMap.put("fee_type", fee_type);
        paramMap.put("total_fee", total_fee);
        paramMap.put("spbill_create_ip", spbill_create_ip);
        paramMap.put("notify_url", notify_url);
        paramMap.put("trade_type", trade_type);
        if ("YES".equals(cnpPayPreParam.getProfitSharing())) {
            paramMap.put("profit_sharing", "Y");//Y:分账、N:不分账，默认不分账
        }
        paramMap.put("sub_openid", sub_openid);
        paramMap.put("sign", WxCommonUtil.md5Sign(paramMap, merchantSecret));

        String data = WxCommonUtil.mapToXml(paramMap);
        String resultStr = WxCommonUtil.requestPost(data, tradeRequestUrl);
        log.info("官方微信服务商小程序支付请求返回报文：\r\n{}", resultStr);

        Map<String, Object> resultMap = WxCommonUtil.xmlToMap(resultStr);
        log.info("微信服务商小程序支付解析结果:{}", resultMap);
        CnpPayPreResult cnpPayPreResult = new CnpPayPreResult();
        cnpPayPreResult.setBankLinkNetWorkStatusEnum(BankLinkNetWorkStatusEnum.FAILED);
        //返回结果为空
        if (resultMap == null || resultMap.isEmpty()) {
            log.info("微信服务商小程序支付返回结果为空！");
            return cnpPayPreResult;
        }
        //通讯失败
        if (StringUtil.isEmpty(resultMap.get("return_code")) || !"SUCCESS".equals(resultMap.get("return_code"))) {
            log.info("微信服务商小程序支付通讯失败！");
            return cnpPayPreResult;
        }
        String resultSign = WxCommonUtil.md5Sign(resultMap, merchantSecret);
        if (!resultSign.equals(resultMap.get("sign"))) {
            log.info("微信服务商小程序支付返回结果验签失败！");
            return cnpPayPreResult;
        }

        if ("SUCCESS".equals(String.valueOf(resultMap.get("return_code")))) {
            if ("SUCCESS".equals(String.valueOf(resultMap.get("result_code")))) {
                cnpPayPreResult.setBankLinkNetWorkStatusEnum(BankLinkNetWorkStatusEnum.SUCCESS);

                String appId = String.valueOf(resultMap.get("sub_appid"));
                String timeStamp = String.valueOf(System.currentTimeMillis());
                String nonceStr = WxCommonUtil.createNonceStr();
                String packageStr = new StringBuilder("prepay_id=").append(resultMap.get("prepay_id")).toString();
                String signType = "MD5";

                SortedMap<String, Object> appletParam = new TreeMap<>();
                appletParam.put("appId", appId);
                appletParam.put("timeStamp", timeStamp);
                appletParam.put("nonceStr", nonceStr);
                appletParam.put("package", packageStr);
                appletParam.put("signType", signType);
                String paySign = WxCommonUtil.md5Sign(appletParam, merchantSecret);
                cnpPayPreResult.gzhRealNamePutDate(appId, packageStr, nonceStr, timeStamp, paySign, signType, cnpPayPreParam.getFrontBackUrl(),"", "");
            }
        }

        return cnpPayPreResult;
    }

    public CnpPayPreResult wxPay(final CnpPayPreParam cnpPayPreParam, String tradeType) {
        return unifiedOrder(cnpPayPreParam, tradeType);
    }

    /**
     * H5支付
     *
     * @param cnpPayPreParam  支付请求参数
     * @return H5支付统一下单返回
     */
    public CnpPayPreResult h5Pay(final CnpPayPreParam cnpPayPreParam) {
        String tradeType = "MWEB";
        return unifiedOrder(cnpPayPreParam, tradeType);
    }


    /**
     * 公众号支付
     *
     * @param cnpPayPreParam  支付请求参数
     * @return 公众号支付统一下单返回
     */
    public CnpPayPreResult gzhPay(final CnpPayPreParam cnpPayPreParam) {
        String tradeType = "JSAPI";
        return unifiedOrder(cnpPayPreParam, tradeType);
    }

    /**
     * 扫码支付
     *
     * @param cnpPayPreParam  支付请求参数
     * @return 扫码支付统一下单返回
     */
    public CnpPayPreResult scanPay(final CnpPayPreParam cnpPayPreParam) {
        String tradeType = "NATIVE";
        return unifiedOrder(cnpPayPreParam, tradeType);
    }

    /**
     * 统一下单
     *
     * @param cnpPayPreParam  统一下单请求参数
     * @return
     */
    private CnpPayPreResult unifiedOrder(final CnpPayPreParam cnpPayPreParam, final String tradeType) {

        String appId = cnpPayPreParam.getAppId();
        String mchId = cnpPayPreParam.getMchId();
        String subMchId = cnpPayPreParam.getSubMerchantNo();

        //终端设备号(门店号或收银设备ID)，注意：PC网页或公众号内支付请传"WEB"
        String deviceInfo = "WEB";
        String nonceStr = WxCommonUtil.createNonceStr();
        String signType = "MD5";
        String feeType = "CNY";
        String totalFee = new DecimalFormat("#0").format(cnpPayPreParam.getPayAmount().multiply(BigDecimal.valueOf(100L)));
        //trade_type=NATIVE，此参数必传。此id为二维码中包含的商品ID，商户自行定义
        String productId = "WEIXIN_SERVICE_PRODUCT";
        String body = cnpPayPreParam.getProductName();
        if (StringUtil.isEmpty(body)) {
            body = "微信支付";
        }
        String outTradeNo = cnpPayPreParam.getTradeOrderNo();
        String spbillCreateIp = cnpPayPreParam.getPayerIp();
        if (StringUtil.isEmpty(spbillCreateIp)) {
            spbillCreateIp = "123.12.12.123";
        }

        String notifyUrl = "";
        if(StringUtils.isNotBlank(cnpPayPreParam.getCallbackNotifyUrl())) {
            notifyUrl = cnpPayPreParam.getCallbackNotifyUrl();
        }
        String md5Key = merchantSecret;
        String requestUrl = tradeRequestUrl;
        String openId = cnpPayPreParam.getOpenId();

        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("appid", appId);
        paramMap.put("mch_id", mchId);
        if(StringUtils.isNotBlank(subMchId)) {
            paramMap.put("sub_mch_id", subMchId);
        }
        paramMap.put("device_info", deviceInfo);
        paramMap.put("nonce_str", nonceStr);
        paramMap.put("sign_type", signType);
        paramMap.put("out_trade_no", outTradeNo);
        paramMap.put("body", body);
        paramMap.put("fee_type", feeType);
        paramMap.put("total_fee", totalFee);
        paramMap.put("spbill_create_ip", spbillCreateIp);
        paramMap.put("trade_type", tradeType);
        paramMap.put("notify_url", notifyUrl);
//        if (PublicEnum.YES.name().equals(cnpPayPreParam.getProfitSharing())) {
//            paramMap.put("profit_sharing", "Y");//Y:分账、N:不分账，默认不分账
//        }
        paramMap.put("profit_sharing", "N");//Y:分账、N:不分账，默认不分账
        paramMap.put("product_id", productId);
        //不能用信用卡支付
        Map<String, Object> map = cnpPayPreParam.getOtherMap();
        if(map !=null && map.containsKey("limitPay")) {
            paramMap.put("limit_pay", cnpPayPreParam.getOtherMap().get("limitPay"));
        }

        if ("JSAPI".equals(tradeType)) {
            paramMap.put("openid", openId);
        }
        paramMap.put("sign", WxCommonUtil.md5Sign(paramMap, md5Key));

        String data = WxCommonUtil.mapToXml(paramMap);
        String result = WxCommonUtil.requestPost(data, requestUrl);
//        log.info("微信服务商--统一下单返回结果:\r\n{}", result);

        Map<String, Object> resultMap = WxCommonUtil.xmlToMap(result);
//        log.info("微信服务商--统一下单解析结果:{}", resultMap);
        CnpPayPreResult cnpPayPreResult = new CnpPayPreResult();

        cnpPayPreResult.setBankLinkNetWorkStatusEnum(BankLinkNetWorkStatusEnum.FAILED);
        //返回结果为空
        if (resultMap == null || resultMap.isEmpty()) {
            log.info("微信服务商--统一下单返回结果为空！");
            return cnpPayPreResult;
        }
        //通讯失败
        if (StringUtil.isEmpty(resultMap.get("return_code")) || !"SUCCESS".equals(resultMap.get("return_code"))) {
            log.info("微信服务商--扫码支付通讯失败！");
//            cnpPayPreResult.setPayMessage(String.valueOf(resultMap.get("err_code_des")));
            cnpPayPreResult.setPayMessage(String.valueOf(resultMap.get("return_msg")));
            return cnpPayPreResult;
        }
        SortedMap<String, Object> responseMap = new TreeMap<>();
        responseMap.putAll(resultMap);
        String resultSign = WxCommonUtil.md5Sign(responseMap, md5Key);
        if (!resultSign.equals(String.valueOf(resultMap.get("sign")))) {
            log.info("微信服务商--扫码支付返回结果验签失败！");
            return cnpPayPreResult;
        }

        if ("SUCCESS".equals(resultMap.get("result_code"))) {
            cnpPayPreResult.setBankLinkNetWorkStatusEnum(BankLinkNetWorkStatusEnum.SUCCESS);
            cnpPayPreResult.setBankOrderNo(MapUtils.getString(resultMap, "transaction_id"));
            if ("JSAPI".equals(tradeType)) {
                log.info("tradeType is:[{}]", tradeType);
                String gzhAppId = String.valueOf(resultMap.get("appid"));
                String gzhTimeStamp = System.currentTimeMillis() + "";
                String packageInfo = new StringBuilder("prepay_id=").append(resultMap.get("prepay_id")).toString();
                String gzhNonceStr = WxCommonUtil.createNonceStr();
                SortedMap<String, Object> gzhMap = new TreeMap();

                gzhMap.put("appId", gzhAppId);
                gzhMap.put("nonceStr", gzhNonceStr);
                gzhMap.put("timeStamp", gzhTimeStamp);
                gzhMap.put("package", packageInfo);
                gzhMap.put("signType", "MD5");

//                String redirectUrl = "";

//                String paySign = WxCommonUtil.md5Sign(gzhMap, md5Key);
//                Map<String, String> resMap = new HashMap<String, String>();
//                resMap.put("appId", appId);
//                resMap.put("timeStamp", gzhTimeStamp);
//                resMap.put("nonceStr", nonceStr);
//                resMap.put("packageStr", packageInfo);
//                resMap.put("signType", signType);
//                resMap.put("paySign", paySign);
//                String jsonStr = JSONObject.toJSONString(resMap);
//                // 保存到payMessage
//                cnpPayPreResult.setPayMessage(jsonStr);

                cnpPayPreResult.gzhRealNamePutDate(gzhAppId, packageInfo, gzhNonceStr, gzhTimeStamp, WxCommonUtil.md5Sign(gzhMap, md5Key), "MD5", "","", "");
            } else if("MWEB".equals(tradeType)){
                log.info("tradeType is:[{}]", tradeType);

                /**
                 *
                 * 生成二次签名，并返回数据
                 * 返回给移动端的数据
                 */
                String h5AappId = String.valueOf(resultMap.get("appid"));
                String h5TimeStamp = System.currentTimeMillis() + "";
                String packageInfo = new StringBuilder("prepay_id=").append(resultMap.get("prepay_id")).toString();
                String h5NonceStr = WxCommonUtil.createNonceStr();
                SortedMap<String, Object> h5Map = new TreeMap();

                h5Map.put("appId", h5AappId);
                h5Map.put("nonceStr", h5NonceStr);
                h5Map.put("timeStamp", h5TimeStamp);
                //微信生成的预支付回话标识，用于后续接口调用中使用，该值有效期为2小时,针对H5支付此参数无特殊用途
                h5Map.put("package", packageInfo);
                h5Map.put("signType", "MD5");
                h5Map.put("sign", WxCommonUtil.md5Sign(h5Map, md5Key));
                /**
                 * mweb_url为拉起微信支付收银台的中间页面，可通过访问该url来拉起微信客户端，完成支付,mweb_url的有效期为5分钟。
                 * 支付完成后，跳转至redirect_url
                 */
                String userId = MapUtils.getString(cnpPayPreParam.getOtherMap(), "userId");
                String mwebUrl = String.valueOf(resultMap.get("mweb_url"));
                String redirectUrl = "";
                String clientType = cnpPayPreParam.getClientType();
                if("ios".equals(clientType)) {
                    String domain = MapUtils.getString(cnpPayPreParam.getOtherMap(), "hztPayDomain", "lianchuanghj.com");
                    redirectUrl = mwebUrl + "&redirect_url="+ domain + "://";

                } else {
                    String frontBackUrl = cnpPayPreParam.getFrontBackUrl();
                    redirectUrl = mwebUrl + "&redirect_url="+ UrlUtils.getURLEncoderString(frontBackUrl);
//                    String frontBackUrl = cnpPayPreParam.getFrontBackUrl() + "#/payPlatform?orderNo=" +  cnpPayPreParam.get +"&mchAcctNo="+cnpPayPreParam.getMerchantNo() + "&userId=" + userId;
//                    redirectUrl = mwebUrl + "&redirect_url="+ UrlUtils.getURLEncoderString(frontBackUrl);
                }

                h5Map.put("mweb_url", redirectUrl);
                log.info("-----微信h5支付，微信支付地址，mweb_url:{}", redirectUrl);

                String jsonStr = JSONObject.toJSONString(h5Map);
                cnpPayPreResult.setPayMessage(jsonStr);
//                cnpPayPreResult.gzhRealNamePutDate(h5AappId, packageInfo, gzhNonceStr, gzhTimeStamp, WxCommonUtil.md5Sign(h5Map, md5Key), "MD5", "", "");

            } else if("APP".equals(tradeType)){
                log.info("tradeType is:[{}]", tradeType);

                String appAppId = String.valueOf(resultMap.get("appid"));
                String partnerId = String.valueOf(resultMap.get("mch_id"));
                String prepayId = String.valueOf(resultMap.get("prepay_id"));
                String appNonceStr = WxCommonUtil.createNonceStr();
                //官方要求‌：微信支付文档明确标注 timeStamp 为 string(10)
//                String appTimeStamp = System.currentTimeMillis() + "";
                long appTimeStamp = System.currentTimeMillis() / 1000;
                String packageStr = "Sign=WXPay";

                SortedMap<String, Object> appMap = new TreeMap<>();
                appMap.put("appid", appAppId);
                appMap.put("partnerid", partnerId);
                appMap.put("prepayid", prepayId);
                appMap.put("package", packageStr);
                appMap.put("noncestr", appNonceStr);
                appMap.put("timestamp", appTimeStamp);
                String appSign = WxCommonUtil.md5Sign(appMap, md5Key);

                Map<String, String> appResMap = new HashMap<>();
                appResMap.put("appid", appAppId);
                appResMap.put("partnerid", partnerId);
                appResMap.put("prepayid", prepayId);
                appResMap.put("package", packageStr);
                appResMap.put("noncestr", appNonceStr);
                appResMap.put("timestamp", String.valueOf(appTimeStamp));
                appResMap.put("sign", appSign);

                String jsonStr = JSONObject.toJSONString(appResMap);
                log.info("微信APP支付返回结果: {}", jsonStr);
                cnpPayPreResult.setPayMessage(jsonStr);

            } else {
                cnpPayPreResult.setPayMessage(String.valueOf(resultMap.get("code_url")));
            }
        } else {
            cnpPayPreResult.setBankReturnMsg(String.valueOf(resultMap.get("err_code_des")));
        }
        return cnpPayPreResult;
    }

    /**
     * 交易查询
     *
     * @param orderQueryParam 交易查询参数
     * @param bankChannelCode 银行渠道配置信息
     * @return
     */
//    public OrderQueryResult orderQuery(final OrderQueryParam orderQueryParam) {
//        String appId = bankChannelCode.getField1();
//        String mchId = bankChannelCode.getBankMerchantNo();
//        String subMchId = orderQueryParam.getSubMerchantNo();
//        String sub_appid = orderQueryParam.getSubMerchantPayKey();
//        String outTradeNo = orderQueryParam.getBankOrderNo();
//        String md5Key = merchantSecret;
//        String nonceStr = WxCommonUtil.createNonceStr();
//        String queryUrl = bankChannelCode.getTradeQueryUrl();
//
//        Map<String, Object> paramMap = new HashMap<>();
//        paramMap.put("appid", appId);
//        paramMap.put("mch_id", mchId);
//        paramMap.put("sub_mch_id", subMchId);
//        if (StringUtil.isNotNull(sub_appid)) {
//            paramMap.put("sub_appid", sub_appid);
//        }
//        paramMap.put("out_trade_no", outTradeNo);
//        paramMap.put("nonce_str", nonceStr);
//        paramMap.put("sign", WxCommonUtil.md5Sign(paramMap, md5Key));
//
//        String data = WxCommonUtil.mapToXml(paramMap);
//        String result = WxCommonUtil.requestPost(data, queryUrl);
//        log.info("微信服务商--交易查询返回结果:\r\n{}", result);
//
//        Map<String, Object> resultMap = WxCommonUtil.xmlToMap(result);
//        log.info("微信服务商--交易查询解析结果:{}", resultMap);
//
//        OrderQueryResult orderQueryResult = new OrderQueryResult();
//        orderQueryResult.setBankOrderNo(orderQueryParam.getBankOrderNo());
//        orderQueryResult.setTradeStatusEnum(TradeStatusEnum.UNKNOWN);
//        orderQueryResult.setBankSuccessTime(new Date());
//
//        //返回结果为空
//        if (resultMap == null || resultMap.isEmpty()) {
//            log.info("微信服务商--交易查询返回结果为空！");
//            return orderQueryResult;
//        }
//        //通讯失败
//        if (StringUtil.isEmpty(resultMap.get("return_code")) || !"SUCCESS".equals(resultMap.get("return_code"))) {
//            log.info("微信服务商--交易查询通讯失败！");
//            return orderQueryResult;
//        }
//        String resultSign = WxCommonUtil.md5Sign(resultMap, md5Key);
//        if (!resultSign.equals(resultMap.get("sign"))) {
//            log.info("微信服务商--交易查询返回结果验签失败！");
//            return orderQueryResult;
//        }
//
//        if ("SUCCESS".equals(resultMap.get("result_code"))) {
//            if ("SUCCESS".equals(resultMap.get("trade_state"))) {
//                orderQueryResult.setTradeStatusEnum(TradeStatusEnum.SUCCESS);
//                orderQueryResult.setBankTrxNo(String.valueOf(resultMap.get("transaction_id")));
//            } else if ("PAYERROR".equals(resultMap.get("trade_state"))) {
//                orderQueryResult.setTradeStatusEnum(TradeStatusEnum.FAILED);
//            } else {
//                orderQueryResult.setTradeStatusEnum(TradeStatusEnum.WAITING_PAYMENT);
//            }
//        }
//
//        return orderQueryResult;
//
//    }

    /**
     * 通知
     *
     * @param notifyVerifyParam 通知参数
     * @return
     */
    public NotifyVerifyResult verify(final NotifyVerifyParam notifyVerifyParam) {
        NotifyVerifyResult notifyVerifyResult = new NotifyVerifyResult();
        notifyVerifyResult.setBankChannelCode(notifyVerifyParam.getBankChannelCode());
        notifyVerifyResult.setVerify(false);

        Map<String, Object> map = notifyVerifyParam.getParamMap();
        if (map.isEmpty()) {
            log.info("微信服务商--通知参数为空！");
            return notifyVerifyResult;
        }

        String xmlStr = String.valueOf(map.get("bankChannelReturnMsg"));
        Map<String, Object> resultMap = WxCommonUtil.xmlToMap(xmlStr);
        log.info("微信服务商--通知解析结果:{}", resultMap);

        //返回结果为空
        if (resultMap == null || resultMap.isEmpty()) {
            log.info("微信服务商--通知返回结果为空！");
            return notifyVerifyResult;
        }
        //通讯失败
        if (StringUtil.isEmpty(resultMap.get("return_code")) || !"SUCCESS".equals(resultMap.get("return_code"))) {
            log.info("微信服务商--通知失败！");
            return notifyVerifyResult;
        }

        String resultSign = WxCommonUtil.md5Sign(resultMap, merchantSecret);
        if (!resultSign.equals(resultMap.get("sign"))) {
            log.info("微信服务商--通知返回结果验签失败！");
            return notifyVerifyResult;
        }

        notifyVerifyResult.setVerify(true);
        if ("SUCCESS".equals(resultMap.get("result_code"))) {
            log.info("微信服务商--通知订单号：{}", resultMap.get("out_trade_no"));
            notifyVerifyResult.setOrderNo(String.valueOf(resultMap.get("out_trade_no")));
            notifyVerifyResult.setBankOrderNo(String.valueOf(resultMap.get("transaction_id")));
            notifyVerifyResult.setTradeStatusEnum(TradeStatusEnum.SUCCESS);
            notifyVerifyResult.setBankTrxNo(String.valueOf(resultMap.get("transaction_id")));
            notifyVerifyResult.setResponseStr("SUCCESS");

//            notifyVerifyResult.setBankSuccessTime();
        }

        return notifyVerifyResult;
    }

}
