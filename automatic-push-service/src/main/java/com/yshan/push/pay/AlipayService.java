package com.yshan.push.pay;

import com.alibaba.fastjson.JSONObject;
import com.alipay.api.AlipayClient;
import com.alipay.api.diagnosis.DiagnosisUtils;
import com.alipay.api.domain.AlipayTradeAppPayModel;
import com.alipay.api.domain.AlipayTradeWapPayModel;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradeAppPayRequest;
import com.alipay.api.request.AlipayTradeWapPayRequest;
import com.alipay.api.response.AlipayTradeAppPayResponse;
import com.alipay.api.response.AlipayTradeWapPayResponse;
import com.yshan.common.core.util.JsonToBean;
import com.yshan.push.enums.TradeStatusEnum;
import com.yshan.push.params.pay.*;
import com.yshan.push.utils.AlipayCommonUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * 支付宝支付服务（基于官方SDK）
 */
@Slf4j
@Service
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class AlipayService {

    @Resource
    private AlipayClient alipayClient;

    @Value("${pay.alipay.publicKey}")
    private String alipayPublicKey;
    @Value("${pay.alipay.aesKey:}")
    private String aesKey;
    @Value("${pay.notify.url}")
    private String alipayNotifyUrl;

    private static final String CHARSET = "utf-8";
    private static final String SIGN_TYPE = "RSA2";

    /**
     * 支付宝APP支付（使用SDK）
     *
     * @param cnpPayPreParam 支付请求参数
     * @return 预下单结果
     */
    public CnpPayPreResult appPay(final CnpPayPreParam cnpPayPreParam) {
        CnpPayPreResult result = new CnpPayPreResult();
        result.setBankLinkNetWorkStatusEnum(BankLinkNetWorkStatusEnum.FAILED);

        try {
            String outTradeNo = cnpPayPreParam.getTradeOrderNo();
            String totalAmount = new DecimalFormat("#0.00").format(cnpPayPreParam.getPayAmount());
            String subject = cnpPayPreParam.getProductName();
            if (StringUtils.isBlank(subject)) {
                subject = "信号蜂巢会员订阅";
            }
            String notifyUrl = cnpPayPreParam.getCallbackNotifyUrl();
            if (StringUtils.isBlank(notifyUrl)) {
                notifyUrl = alipayNotifyUrl;
            }

            // 构建 SDK 请求模型
            AlipayTradeAppPayModel model = new AlipayTradeAppPayModel();
            /**
             * 商品主类型
             * 支付宝支付用 0—虚拟类商品；1—实物类商品
             * 虚拟类商品不支持使用花呗渠道
             */
//            model.setGoodsType("1");
            model.setOutTradeNo(outTradeNo);
            model.setTotalAmount(totalAmount);
            model.setSubject(subject);
            model.setProductCode("QUICK_MSECURITY_PAY");
            // 设置超时关闭该订单时间
            model.setTimeExpire(LocalDateTime.now().plusMinutes(30).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

            // 构建请求
            AlipayTradeAppPayRequest request = new AlipayTradeAppPayRequest();
            request.setBizModel(model);
            request.setNotifyUrl(notifyUrl);
            request.setReturnUrl(cnpPayPreParam.getFrontBackUrl());
            // 启用接口内容AES加密（需配合 AlipayClient.setEncryptKey）
            if (StringUtils.isNotBlank(aesKey)) {
                request.setNeedEncrypt(true);
            }
            // 调试：打印未加密的 biz_content（生产环境建议设为 DEBUG 级别）
            log.info("支付宝APP支付，请求报文: {}", JSONObject.toJSONString(model));
            // SDK sdkExecute：只生成签名字符串，不发起 HTTP 请求，由 APP 客户端调用支付宝 SDK
            AlipayTradeAppPayResponse response = alipayClient.sdkExecute(request);
            log.info("支付宝APP支付，返回报文: {}", response.getBody());
            if (response.isSuccess()) {
                result.setBankLinkNetWorkStatusEnum(BankLinkNetWorkStatusEnum.SUCCESS);
                result.setPayMessage(response.getBody());
            } else {
                result.setPayMessage("支付宝APP支付下单失败: " + response.getSubMsg());
                //调用失败的时候获取诊断链接
                String diagnosisUrl = DiagnosisUtils.getDiagnosisUrl(response);
                log.info("----diagnosisUrl:{}", diagnosisUrl);
            }

        } catch (Exception e) {
            log.error("支付宝APP支付异常", e);
            result.setPayMessage("系统异常: " + e.getMessage());
        }

        return result;
    }


    /**
     * 支付宝H5支付
     * @return
     */
    public CnpPayPreResult h5Pay(CnpPayPreParam cnpPayPreParam) {

        CnpPayPreResult result = new CnpPayPreResult();
        result.setBankLinkNetWorkStatusEnum(BankLinkNetWorkStatusEnum.FAILED);


        String product_code = "QUICK_WAP_WAY";//销售产品码
        String outTradeNo = cnpPayPreParam.getTradeOrderNo();
        String totalAmount = new DecimalFormat("#0.00").format(cnpPayPreParam.getPayAmount());
        String subject = cnpPayPreParam.getProductName();
        if (StringUtils.isBlank(subject)) {
            subject = "信号蜂巢会员订阅";
        }
        
        AlipayTradeWapPayRequest request = new AlipayTradeWapPayRequest();
        request.setNotifyUrl(cnpPayPreParam.getCallbackNotifyUrl()); // 回调地址
        request.setReturnUrl(cnpPayPreParam.getFrontBackUrl());

        AlipayTradeWapPayModel model = new AlipayTradeWapPayModel();
        // 描述信息 添加附加数据
        model.setSubject(subject); // 商品标题
        model.setOutTradeNo(outTradeNo); // 商家订单编号
        // 设置超时关闭该订单时间
        model.setTimeExpire(LocalDateTime.now().plusMinutes(30).format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        model.setTotalAmount(totalAmount); // 订单总金额
        model.setProductCode(product_code); // 销售产品码，商家和支付宝签约的产品码，为固定值QUICK_MSECURITY_PAY

        model.setAuthToken(null);// 签约商户才填
        /**
         * 商品主类型
         * 支付宝支付用 0—虚拟类商品；1—实物类商品
         * 虚拟类商品不支持使用花呗渠道
         * 
         */
        model.setGoodsType("0");
        request.setBizModel(model);

        String returnStr = "";
        // 发送请求并接收响应
        AlipayTradeWapPayResponse response = null;
        try {

            log.info("支付宝H5支付请求报文:{}", JsonToBean.beanToMap(request));
            response = alipayClient.pageExecute(request);
            log.info("支付宝H5支付返回报文:{}", JsonToBean.beanToMap(response));
            if (response.isSuccess()) {
                log.info("支付宝H5支付请求成功!");
                result.setBankLinkNetWorkStatusEnum(BankLinkNetWorkStatusEnum.SUCCESS);
                result.setPayMessage(response.getBody());
            } else {
                log.info("支付宝H5支付请求成功!");
                result.setPayMessage("支付宝H5支付下单失败: " + response.getSubMsg());
                //调用失败的时候获取诊断链接
                String diagnosisUrl = DiagnosisUtils.getDiagnosisUrl(response);
                log.info("----diagnosisUrl:{}", diagnosisUrl);
            }

        } catch (Exception e) {
            e.printStackTrace();
            // 创建支付宝订单失败
            log.info("Ali wap create trade order error: {},{}", outTradeNo, e.getMessage());
        }
        return result;

    }


    /**
     * 支付宝异步通知验签
     * <p>
     * 验签使用 SDK 的 {@link AlipaySignature#rsaCheckV1}，AES 解密使用自定义工具类。
     * </p>
     *
     * @param notifyVerifyParam 通知验签参数
     * @return 验签结果
     */
    public NotifyVerifyResult verify(NotifyVerifyParam notifyVerifyParam) {
        NotifyVerifyResult result = new NotifyVerifyResult();
        result.setVerify(false);
        result.setBankChannelCode(notifyVerifyParam.getBankChannelCode());

        try {
            Map<String, Object> paramMap = notifyVerifyParam.getParamMap();
            log.info("支付宝异步通知原始参数: {}", JSONObject.toJSONString(paramMap));

            // 转换为 String 类型 Map
            Map<String, String> verifyMap = new HashMap<>();
            String sign = null;
            String encryptType = null;
            String encryptedResponse = null;
            for (Map.Entry<String, Object> entry : paramMap.entrySet()) {
                String key = entry.getKey();
                String value = entry.getValue() != null ? entry.getValue().toString() : "";
                if ("sign".equals(key)) {
                    sign = value;
                } else if ("sign_type".equals(key)) {
                    continue;
                } else if ("encrypt_type".equals(key)) {
                    encryptType = value;
                } else if ("response".equals(key)) {
                    encryptedResponse = value;
                }
                verifyMap.put(key, value);
            }

            if (StringUtils.isBlank(sign)) {
                log.error("支付宝异步通知缺少sign参数");
                return result;
            }

            // 使用 SDK 验签
            boolean verifyResult = AlipaySignature.rsaCheckV1(verifyMap, alipayPublicKey, CHARSET, SIGN_TYPE);
            if (!verifyResult) {
                log.error("支付宝异步通知验签失败");
                return result;
            }

            // 如果启用了AES加密，解密 response 字段获取实际业务数据
            Map<String, Object> notifyData;
            if ("AES".equalsIgnoreCase(encryptType) && StringUtils.isNotBlank(encryptedResponse)) {
                if (StringUtils.isBlank(aesKey)) {
                    log.error("支付宝异步通知启用了AES加密，但未配置 aesKey");
                    return result;
                }
                String decryptedJson = AlipayCommonUtil.aesDecrypt(encryptedResponse, aesKey);
                if (StringUtils.isBlank(decryptedJson)) {
                    log.error("支付宝异步通知AES解密失败");
                    return result;
                }
                log.info("支付宝异步通知AES解密成功");
                notifyData = JSONObject.parseObject(decryptedJson);
            } else {
                notifyData = new HashMap<>(paramMap);
            }

            result.setVerify(true);

            // 解析通知内容
            String tradeStatus = MapUtils.getString(notifyData, "trade_status");
            String outTradeNo = MapUtils.getString(notifyData, "out_trade_no");
            String tradeNo = MapUtils.getString(notifyData, "trade_no");
            String totalAmount = MapUtils.getString(notifyData, "total_amount");
            String gmtPayment = MapUtils.getString(notifyData, "gmt_payment");

            result.setOrderNo(outTradeNo);
            result.setBankOrderNo(tradeNo);
            if (StringUtils.isNotBlank(totalAmount)) {
                result.setPayAmount(new BigDecimal(totalAmount));
            }
            result.setBankStatus(tradeStatus);

            // 交易状态映射
            if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
                result.setTradeStatusEnum(TradeStatusEnum.SUCCESS);
                if (StringUtils.isNotBlank(gmtPayment)) {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                    result.setBankSuccessTime(LocalDateTime.parse(gmtPayment, formatter));
                }
                result.setResponseStr("success");
            } else if ("TRADE_CLOSED".equals(tradeStatus)) {
                result.setTradeStatusEnum(TradeStatusEnum.CLOSED);
                result.setResponseStr("success");
            } else {
                result.setTradeStatusEnum(TradeStatusEnum.WAITING_PAYMENT);
                result.setResponseStr("success");
            }

            log.info("支付宝异步通知验签成功, outTradeNo={}, tradeStatus={}", outTradeNo, tradeStatus);

        } catch (Exception e) {
            log.error("支付宝异步通知验签异常", e);
            result.setVerify(false);
        }

        return result;
    }
}
