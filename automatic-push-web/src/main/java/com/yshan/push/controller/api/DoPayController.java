package com.yshan.push.controller.api;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSONObject;
import com.yshan.common.core.util.R;
import com.yshan.common.security.annotation.Inner;
import com.yshan.common.security.util.SecurityUtils;
import com.yshan.push.dto.pay.PayRecordDTO;
import com.yshan.push.entity.Plan;
import com.yshan.push.params.SubscriptionPriceParam;
import com.yshan.push.pay.dto.AppStoreTransactionInfo;
import com.yshan.push.pay.dto.AppleIAPVerifyRequest;
import com.yshan.push.entity.PayOrder;
import com.yshan.push.entity.UserInfo;
import com.yshan.push.params.TradeOrderParam;
import com.yshan.push.params.pay.*;
import com.yshan.push.pay.AlipayService;
import com.yshan.push.pay.AppStoreServerApiService;
import com.yshan.push.pay.AppleIAPService;
import com.yshan.push.pay.WechatPayService;
import com.yshan.push.service.*;
import com.yshan.push.utils.IPUtils;
import com.yshan.push.utils.StringUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 支付控制器
 *
 */
@Slf4j
@RestController
@Tag(description = "支付模块", name = "支付模块")
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@RequestMapping("/pay")
public class DoPayController extends BaseController {

    @Value("${pay.wechat.appId}")
    private String appId;
    @Value("${pay.wechat.miniappId}")
    private String miniappid;
    @Value("${pay.wechat.appAppId}")
    private String appAppId;
    @Value("${pay.wechat.mechId}")
    private String mechId;
    @Value("${pay.wechat.mechSecret}")
    private String mechSecret;

    @Value("${pay.notify.frontUrl}")
    private String frontNotifyUrl;
    @Value("${pay.notify.url}")
    private String notifyUrl;

    @Value("${apple.iap.sandbox:true}")
    private boolean sandbox;
    @Value("${apple.iap.merchCode}")
    private String iapMerchCode;

    private final WechatPayService wechatPayService;
    private final AlipayService alipayService;
    private final UserInfoService userInfoService;
    private final PayOrderService payOrderService;
    private final VariableConfigService variableConfigService;
    private final UserSubscriptionService userSubscriptionService;
    private final PlanService planService;

    private final AppleIAPService appleIAPService;
    private final AppStoreServerApiService appStoreServerApiService;

    @PostMapping("/order/list")
    public R getUserAccount(@RequestBody PayOrderParam orderParam) {
        orderParam.setUserId(SecurityUtils.getUser().getId());
        List<PayRecordDTO> recordDTOList = payOrderService.getPayRecordList(orderParam);
        return R.ok(recordDTOList);
    }

    @Inner(value = false)
    @PostMapping(value = "/apple/storekit/verify")
    public R storekitVerify(@RequestBody AppleIAPVerifyRequest request) {
        AppStoreTransactionInfo transaction = appStoreServerApiService
                .verifyTransactionWithFallback(request.getTransactionId(), request.getOriginalTransactionId());
        log.info("StoreKit 验证transaction={}, 返回结果：{}", request.getTransactionId(),
                JSONObject.toJSONString(transaction));
        return R.ok(transaction);
    }

    @PostMapping(value = "/apple/iap/verify")
    public R verify(@RequestBody AppleIAPVerifyRequest request, HttpServletRequest httpRequest) {

        Map<String, Object> data = null;
        try {
            data = new HashMap<>();
            long userId = SecurityUtils.getUser().getId();
            // ── 1. 基本参数校验 ──────────────────────────────────
            if (StringUtils.isBlank(request.getReceipt())) {
                return R.failed("receipt 不能为空");
            }
            if (StringUtils.isBlank(request.getTransactionId())) {
                return R.failed("transactionId 不能为空");
            }

            log.info("苹果内购验证请求: userId={}, request={}",
                    userId, JSONObject.toJSONString(request));

            /********************************************
             * begin******************************************
             * 新版验证逻辑（推荐，安全可靠）：
             */
            // 直接用 transactionId 查询，不再需要 receipt
            AppStoreTransactionInfo transaction = appStoreServerApiService
                    .verifyTransactionWithFallback(request.getTransactionId(), request.getOriginalTransactionId());
            log.info("苹果内购验证返回报文: {}", JSONObject.toJSONString(transaction));
            // 校验是否已退款
            if (transaction.getRevocationDate() != null) {
                return R.failed("该交易已退款");
            }
            /********************************************
             * end
             ******************************************/

            Plan plan = planService.getByIpaCode(request.getProductId());
            if (plan == null) {
                log.error("Apple IAP 商品不存在: productId={}", request.getProductId());
                return R.failed("商品不存在");
            }
            // PayOrder payOrder =
            // payOrderService.getByChannelOrderNo(request.getTransactionId());
            PayOrder payOrder = payOrderService
                    .getByOriginalTransactionIdAndGoodsCode(transaction.getOriginalTransactionId(), plan.getPlanCode());
            if (payOrder != null) {
                log.info("Apple IAP 重复事务，直接返回成功: transactionId={}", request.getTransactionId());
                data.put("orderId", payOrder.getOrderNo());
                return R.ok(data);
            }

            // 解析订阅到期时间，1779619077000 转换为 LocalDateTime
            long expiresMs = transaction.getExpiresDate();
            long purchaseMs = transaction.getPurchaseDate();// 购买时间
            Instant expiresAt = Instant.ofEpochMilli(expiresMs);
            Instant purchaseAt = Instant.ofEpochMilli(purchaseMs);

            // ── 5. 创建内购订单并激活会员 ────────────────────────
            /**
             * 创建订单
             */
            String orderNo = "T" + System.currentTimeMillis();
            payOrder = new PayOrder();
            payOrder.setOrderNo(orderNo);
            payOrder.setUserId(userId);
            payOrder.setTenantId(SecurityUtils.getTenantId());
            payOrder.setGoodsId(plan.getId());
            payOrder.setGoodsCode(plan.getPlanCode());
            // payOrder.setGoodsCode(request.getProductId());
            payOrder.setGoodsName(plan.getPlanName());

            payOrder.setCategory(1);
            payOrder.setClientType("ios");
            payOrder.setChannelCode("apple_iap");
            payOrder.setAmount(request.getAmount());
            payOrder.setSubject(request.getDescription());
            // String goodsName = plan.getPlanName()+ "-" + plan.getPeriodType();
            payOrder.setPeriod(plan.getPeriodType() + "");
            payOrder.setCurrency("CNY");
            payOrder.setIsFirst(1);
            // 一个用户针对同一个App的所有交易中，originalTransactionId是一样的。这里第一次出现originalTransactionId，它是第一次购买时的交易ID，今后用户的所有交易，都是基于它串成交易历史。
            payOrder.setTransactionId(transaction.getOriginalTransactionId());// 初始订单的 transactionId 作为唯一标识，后续续订会生成新的
                                                                              // transactionId，但 originalTransactionId
                                                                              // 不变
            payOrder.setChannelOrderNo(transaction.getTransactionId());
            payOrder.setStatus(2);// 订单生成
            payOrder.setClientIp(IPUtils.getIpAddr(httpRequest));
            payOrder.setChannelMchId(iapMerchCode);// 苹果IAP的商户ID (Apple ID)
            payOrder.setCreatedTime(LocalDateTime.now());
            payOrder.setPaySuccTime(LocalDateTime.ofInstant(purchaseAt, ZoneId.systemDefault()));

            // 产品编码列表转成string， list转string存储，逗号分割
            request.setReceipt("");// 去除敏感信息
            payOrder.setExtra(JSONObject.toJSONString(request));
            payOrder.setBody(JSONObject.toJSONString(transaction));
            payOrder.setExpireTime(LocalDateTime.ofInstant(expiresAt, ZoneId.systemDefault()));

            payOrderService.save(payOrder);

            log.info("Apple IAP 订单创建成功: userId={}, orderId={}, expiresAt={}",
                    userId, payOrder.getOrderNo(), expiresAt);

            /**
             * 激活会员
             */
            userSubscriptionService.handleSuccessful(payOrder);

            data.put("orderId", orderNo);
            data.put("expiresAt", expiresAt.toString());
            return R.ok(data);

        } catch (Exception e) {
            log.error("Apple IAP 验证异常: transactionId={}, error={}", request.getTransactionId(), e.getMessage(), e);
            return R.failed("Apple IAP 验证失败: " + e.getMessage());
        }

    }

    /**
     * 调用慧账通收单接口获取收银台地址
     * 
     * @param param
     */
    @Operation(summary = "预下单接口", description = "预下单接口")
    @PostMapping(value = "/unifiedorder")
    public R unifiedorder(@Valid @RequestBody TradeOrderParam param, HttpServletRequest request) {

        if (StringUtils.isBlank(param.getPlanCode())) {
            log.info("用户未选择订阅品种");
            return R.failed("请选择订阅套餐");
        }

        try {

            String requetMapStr = JSONObject.toJSONString(param);
            log.info("订单支付V2，请求参数: {}", requetMapStr);

            int tenantId = SecurityUtils.getTenantId();
            long uid = SecurityUtils.getUser().getId();
            UserInfo userInfo = userInfoService.getById(uid);
            String openId = userInfo.getOpenid();
            if ("h5".equals(param.getClientType())) {
                openId = param.getOpenId();
            }

            CnpPayPreParam cnpPayPreParam = new CnpPayPreParam();
            if ("miniprogram".equals(param.getClientType())) {
                cnpPayPreParam.setAppId(miniappid);// 小程序APPID
            } else if ("app".equals(param.getClientType())) {
                cnpPayPreParam.setAppId(appAppId);
            } else {
                cnpPayPreParam.setAppId(appId);// 公众号APPID
            }
            cnpPayPreParam.setOpenId(openId);
            cnpPayPreParam.setMchId(mechId);// 商户号

            // cnpPayPreParam.setPayAmount(BigDecimal.valueOf(0.1));//测试订单
            // 测试控制开关，如果是测试开关，则支付金额为0.1元
            String isTest = variableConfigService.getByCode("IS_TEST_CONTROL");
            String testUserId = variableConfigService.getByCode("TEST_USER_LIST");// 测试用户列表
            List<Long> userIdList = new ArrayList<>();
            if (StringUtils.isNotBlank(testUserId)) {
                String[] userIds = testUserId.split(",");
                for (String idStr : userIds) {
                    if (StringUtils.isNotBlank(idStr)) {
                        userIdList.add(Long.valueOf(idStr));
                    }
                }
            }

            // 如果没有传入category，则默认是1，会员,
            if (param.getCategory() == null) {
                param.setCategory(1);
            }

            boolean isNewUser = true;
            BigDecimal amount = BigDecimal.ZERO;
            Plan plan = planService.getByPlanCode(param.getPlanCode());
            if (plan == null) {
                log.error("订阅计划不存在，planCode={}", param.getPlanCode());
                return R.failed("订阅计划不存在");
            }

            /**
             * 支付金额需要重新计算，不能根据前端传值进行支付，防止篡改金额
             */
            if (StringUtils.isNotBlank(isTest) && "1".equals(isTest) && userIdList.contains(uid)) {
                amount = BigDecimal.valueOf(0.1);// 测试订单
            } else {

                amount = plan.getDiscountPrice() != null ? plan.getDiscountPrice() : plan.getPriceAmount();
                if (amount == null) {
                    return R.failed("套餐价格未配置");
                }

                /**
                 * 新用户首次购买的处理逻辑
                 * todo
                 */
                // 查询用户是否有过付费记录
                long payCount = payOrderService.getCountByPlanCode(param.getPlanCode(), "2,3");
                if (payCount > 0) {
                    isNewUser = false;
                }
                if (isNewUser) {
                    // //这里可以加上新用户优惠逻辑
                }
            }

            cnpPayPreParam.setPayAmount(amount);// 支付金额，单位元
            String goodsName = param.getPlanName() + "-" + param.getPeriod();
            cnpPayPreParam.setProductName(StringUtil.filterSpecialStr(param.getDescription()));// 产品名称
            // String outTradeNo = SerialnoUtils.getSerialno();// 商户订单号
            String orderNo = "T" + System.currentTimeMillis();
            cnpPayPreParam.setTradeOrderNo(orderNo);// 商户订单号
            cnpPayPreParam.setClientType(param.getClientType());
            cnpPayPreParam.setPayerIp(IPUtils.getIpAddr(request));
            // cnpPayPreParam.setPaymentRecordId(rpTradePaymentRecord.getId());// 支付记录ID
            cnpPayPreParam.setCurrency(0);// 币种

            if (StringUtils.isNotBlank(param.getSuccessRedirect())) {
                cnpPayPreParam.setFrontBackUrl(param.getSuccessRedirect());
            } else {
                cnpPayPreParam.setFrontBackUrl(frontNotifyUrl);
            }
            cnpPayPreParam.setPayStopFrontBackUrl("");// 支付中断后的前端地址，这么默认未收银台地址
            String payNotifyUrl = notifyUrl + "/" + param.getPayType();
            cnpPayPreParam.setCallbackNotifyUrl(payNotifyUrl);

            String tradeType = param.getPayCode();
            log.info("调用支付收单接口, payType={}, 请求参数：{}", param.getPayType(), JSONObject.toJSONString(cnpPayPreParam));
            CnpPayPreResult payPreResult;
            if ("ALIPAY".equalsIgnoreCase(param.getPayType())) {
                // 支付宝支付
                if ("alipay_app".equals(tradeType)) {
                    payPreResult = alipayService.appPay(cnpPayPreParam);
                } else {
                    payPreResult = alipayService.h5Pay(cnpPayPreParam);
                }
            } else {
                // 微信支付（默认）
                payPreResult = wechatPayService.wxPay(cnpPayPreParam, tradeType);
            }
            log.info("调用支付收单接口返回报文：{}", JSONObject.toJSONString(payPreResult));
            if (!"SUCCESS".equals(payPreResult.getBankLinkNetWorkStatusEnum().name())) {
                log.info("调用支付收单接口失败: {}", payPreResult.getPayMessage());
                return R.failed(payPreResult.getPayMessage());
            }

            LocalDateTime orderTime = LocalDateTime.now();

            /**
             * 创建订单
             */
            PayOrder payOrder = new PayOrder();
            payOrder.setOrderNo(orderNo);
            payOrder.setTenantId(tenantId);
            payOrder.setUserId(uid);
            payOrder.setCategory(param.getCategory());
            payOrder.setClientType(param.getClientType());
            payOrder.setChannelCode(param.getPayType());
            payOrder.setAmount(cnpPayPreParam.getPayAmount());
            payOrder.setSubject(cnpPayPreParam.getProductName());
            payOrder.setGoodsId(plan.getId());
            payOrder.setGoodsCode(plan.getPlanCode());
            payOrder.setGoodsName(goodsName);
            payOrder.setPeriod(param.getPeriod());
            payOrder.setCurrency("CNY");
            payOrder.setIsFirst(isNewUser ? 1 : 0);
            // payOrder.setTransactionId(transactionId);
            payOrder.setStatus(0);// 订单生成
            payOrder.setClientIp(cnpPayPreParam.getPayerIp());
            payOrder.setChannelMchId(mechId);
            payOrder.setNotifyUrl(payNotifyUrl);
            payOrder.setCreatedTime(orderTime);

            // 产品编码列表转成string， list转string存储，逗号分割
            payOrder.setExtra(JSONObject.toJSONString(param));

            payOrderService.save(payOrder);

            if ("ALIPAY".equalsIgnoreCase(param.getPayType())) {
                // uni-app requestPayment 使用 orderInfo；保留 orderString 兼容现有客户端。
                JSONObject alipayData = new JSONObject();
                alipayData.put("orderString", payPreResult.getPayMessage());
                alipayData.put("orderNo", orderNo);
                log.info("支付宝预下单返回结果: {}", alipayData);
                return R.ok(alipayData, "支付宝APP支付接口调用成功");
            } else {
                // 微信支付：payMessage 是 JSON 字符串
                JSONObject JsonData = JSONObject.parseObject(payPreResult.getPayMessage());
                JsonData.put("tradeType", tradeType);
                JsonData.put("orderNo", orderNo);
                log.info("预下单返回结果: {}", JsonData);
                return R.ok(JsonData, "微信" + param.getClientType() + "支付接口调用成功");
            }

        } catch (Exception e) {
            e.printStackTrace();
            log.info("预下单支付失败: {}", e.getMessage());
            return R.failed("系统异常, 请稍后再试");
        }
    }

    @Inner(value = false)
    @RequestMapping(value = "/notify/{bankChanelCode}")
    public void cashierNotify(@PathVariable("bankChanelCode") String bankChanelCode,
            HttpServletResponse httpServletResponse) {

        Map<String, Object> responseMap = null;
        try {

            responseMap = getParameterMap();
            log.info("通道方异步通知返回结果{}", responseMap);

            if (responseMap.isEmpty()) {
                responseMap = new HashMap();
                String inputStreamToString = getRequestInputStreamToString();
                responseMap.put("bankChannelReturnMsg", inputStreamToString);
                log.info("通道方异步通知返回结果{}", inputStreamToString);
            }

            // 数据验签 - 根据渠道路由不同验签服务
            NotifyVerifyParam notifyVerifyParam = new NotifyVerifyParam();
            notifyVerifyParam.setBankChannelCode(bankChanelCode);
            notifyVerifyParam.setParamMap(responseMap);
            NotifyVerifyResult notifyVerifyResult;
            if ("ALIPAY".equalsIgnoreCase(bankChanelCode)) {
                notifyVerifyResult = alipayService.verify(notifyVerifyParam);
            } else {
                notifyVerifyResult = wechatPayService.verify(notifyVerifyParam);
            }
            log.info("订单{} 通道方数据验签,返回结果：{}", JSONObject.toJSONString(notifyVerifyResult));
            if (notifyVerifyResult == null) {
                log.info("渠道{}验签失败", bankChanelCode);
                return;
            }

            if (notifyVerifyResult.isVerify()) {// 验签成功

                if (StringUtils.isBlank(notifyVerifyResult.getOrderNo())) {
                    log.info("订单不存在：{}", JSONObject.toJSONString(notifyVerifyResult));
                    return;
                }

                /**
                 * 订单完成处理
                 * 1、记录用户支付记录
                 * 2、更新用户会员状态，会员过期时间等
                 * 3、发送通知等
                 */
                PayOrder payOrder = payOrderService.getByOrderNo(notifyVerifyResult.getOrderNo());
                if (payOrder == null) {
                    log.info("订单{} 不存在", notifyVerifyResult.getOrderNo());
                    return;
                }

                if (payOrder.getStatus() == 2 || payOrder.getStatus() == 3) {
                    log.info("订单{} 已处理完成，无需重复处理", notifyVerifyResult.getOrderNo());
                    return;
                }
                /**
                 * 更新订单状态
                 */
                payOrder.setStatus(2);
                payOrder.setPaySuccTime(notifyVerifyResult.getBankSuccessTime() == null ? LocalDateTime.now()
                        : notifyVerifyResult.getBankSuccessTime());
                payOrder.setChannelOrderNo(notifyVerifyResult.getBankOrderNo());
                payOrderService.update(payOrder);

                // 支付成功后的处理逻辑
                userSubscriptionService.handleSuccessful(payOrder);

                log.info("订单{} 订单完成处理", notifyVerifyResult.getOrderNo());
                if (StringUtils.isNotBlank(notifyVerifyResult.getResponseStr())) {
                    log.info("回写上游信息:{}", notifyVerifyResult.getResponseStr());
                    httpServletResponse.getWriter().write(notifyVerifyResult.getResponseStr());
                }

            } else {
                log.info("通道方返回数据验签失败");
            }
        } catch (Exception e) {
            log.info("通道方异步通知处理失败!");
            e.printStackTrace();
        }
    }

    /**
     * App Store Server Notifications V2 回调
     * Apple 在续费/退款/过期等事件发生时主动 POST 此接口
     */
    @Inner(value = false)
    @RequestMapping(value = "/notify/apple")
    public ResponseEntity<Void> handleNotification(@RequestBody Map<String, String> body) {

        log.info("收到 Apple Server Notification: {}", JSONObject.toJSONString(body));
        String signedPayload = body.get("signedPayload");
        if (signedPayload != null) {
            appleIAPService.processNotification(signedPayload);
        }
        // Apple 要求返回 200，否则会重试（最多重试 3 次，间隔 1h/12h/24h）
        return ResponseEntity.ok().build();
    }

}
