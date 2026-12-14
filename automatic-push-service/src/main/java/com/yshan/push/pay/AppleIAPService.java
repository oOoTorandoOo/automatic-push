package com.yshan.push.pay;

import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yshan.push.entity.UserSubscription;
import com.yshan.push.pay.dto.*;
import com.yshan.push.entity.PayOrder;
import com.yshan.push.entity.UserInfo;
import com.yshan.push.service.PayOrderService;
import com.yshan.push.service.UserInfoService;
import com.yshan.push.service.UserSubscriptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Base64;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppleIAPService {

    private static final String PRODUCTION_URL = "https://buy.itunes.apple.com/verifyReceipt";
    private static final String SANDBOX_URL = "https://sandbox.itunes.apple.com/verifyReceipt";

    /** Apple 返回此状态码表示凭证来自沙盒，需切换沙盒地址重试 */
    private static final int STATUS_IS_SANDBOX = 21007;
    private static final int STATUS_OK = 0;

    @Value("${apple.iap.shared-secret:}")
    private String sharedSecret;

    @Value("${apple.iap.sandbox:false}")
    private boolean isSandbox;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final PayOrderService payOrderService;
    private final UserInfoService userInfoService;
    private final UserSubscriptionService userSubscriptionService;

    /**
     * 验证 Apple IAP receipt，自动处理沙盒/生产切换。
     *
     * @param receiptData 客户端上传的 base64 receipt 字符串
     * @return Apple 验证结果，status=0 表示有效
     */
    public AppleReceiptResponse verifyReceipt(String receiptData) {
        // 沙盒模式直接走沙盒地址；生产模式先走生产，遇到 21007 自动降级沙盒
        if (isSandbox) {
            return callApple(SANDBOX_URL, receiptData);
        }

        AppleReceiptResponse response = callApple(PRODUCTION_URL, receiptData);
        if (response != null && STATUS_IS_SANDBOX == response.getStatus()) {
            log.info("Apple IAP: 凭证来自沙盒环境，切换沙盒地址重试");
            response = callApple(SANDBOX_URL, receiptData);
        }
        return response;
    }

    /**
     * 从验证结果中找到与指定 transactionId 匹配的事务。
     */
    public AppleTransactionInfo findTransaction(AppleReceiptResponse response, String transactionId) {
        log.info("查找 Apple 交易: transactionId={}, response={}", transactionId,
                JSONObject.toJSONString(response));

        // 1. 先搜 latest_receipt_info（续期场景）
        if (response.getLatestReceiptInfo() != null) {
            for (AppleTransactionInfo item : response.getLatestReceiptInfo()) {
                if (transactionId.equals(item.getTransactionId())) {
                    return item;
                }
            }
        }
        // 2. 再搜 receipt.in_app（首次购买场景）
        // if (response.getReceipt() != null && response.getReceipt().getInApp() !=
        // null) {
        // for (AppleTransactionInfo item : response.getReceipt().getInApp()) {
        // if (transactionId.equals(item.getTransactionId())) {
        // return item;
        // }
        // }
        // }
        return null;

    }

    private AppleReceiptResponse callApple(String url, String receiptData) {
        try {
            AppleReceiptRequest body = new AppleReceiptRequest(receiptData, sharedSecret, true);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<AppleReceiptRequest> entity = new HttpEntity<>(body, headers);

            ResponseEntity<AppleReceiptResponse> responseEntity = restTemplate.postForEntity(url, entity,
                    AppleReceiptResponse.class);

            // log.info("Apple IAP 验证响应url: [{}]: 响应报文={}", url,
            // JSONObject.toJSONString(responseEntity));
            return responseEntity.getBody();

        } catch (Exception e) {
            log.error("调用 Apple 验证接口失败 [{}]: {}", url, e.getMessage(), e);
            throw new RuntimeException("Apple 凭证验证请求失败: " + e.getMessage());
        }
    }

    /**
     * 处理 Apple 服务器通知，续费/退订等通知，更新会员订单状态。
     * 
     * @param signedPayload
     *                      通知类型说明：http://inzaghi.cn/?p=1047
     */
    public void processNotification(String signedPayload) {
        try {
            // V2 signedPayload 是 JWS，中间段（payload）是 Base64URL 编码的 JSON
            AppleNotificationPayload payload = decodeJws(signedPayload, AppleNotificationPayload.class);
            log.info("收到 Apple 服务器通知: payload={}", JSONObject.toJSONString(payload));
            if (payload == null || payload.getData() == null) {
                return;
            }

            String notificationType = payload.getNotificationType();
            String subtype = payload.getSubtype();
            log.info("Apple 通知类型: {}, subtype: {}", notificationType, subtype);

            // 解码事务信息
            AppleSignedTransactionInfo txInfo = decodeJws(
                    payload.getData().getSignedTransactionInfo(), AppleSignedTransactionInfo.class);
            log.info("解码 Apple 事务信息: {}", JSONObject.toJSONString(txInfo));
            if (txInfo == null) {
                return;
            }

            String originalTransactionId = txInfo.getOriginalTransactionId();
            String transactionId = txInfo.getTransactionId();
            String productId = txInfo.getProductId();

            // PayOrder payOrder =
            // payOrderService.getByoriginalTransactionId(originalTransactionId);
            PayOrder payOrder = payOrderService.getByOriginalTransactionIdAndGoodsCode(originalTransactionId,
                    productId);
            if (payOrder == null) {
                log.info("用户首次购买，未找到对应的订单: originalTransactionId={}, transactionId={}, productId={}",
                        originalTransactionId, transactionId, productId);
                return;
            }
            switch (notificationType) {
                case "SUBSCRIBED": // 指示客户订阅了自动续订订阅
                    payOrder.setTransactionId(transactionId);
                    Long signedDateMs = txInfo.getSignedDate();
                    Long expiresDateMs = txInfo.getExpiresDate();
                    payOrder.setExpireTime(
                            LocalDateTime.ofInstant(Instant.ofEpochMilli(expiresDateMs), ZoneId.systemDefault()));
                    payOrder.setPaySuccTime(
                            LocalDateTime.ofInstant(Instant.ofEpochMilli(signedDateMs), ZoneId.systemDefault()));
                    // 如果subtype是INITIAL_BUY，则客户首次通过家庭共享购买或获得对该订阅的访问权限。如果subtype是RESUBSCRIBE，则用户通过家庭共享重新订阅或获得对同一订阅或同一订阅组内另一个订阅的访问权限。
                    payOrder.setErrCode(subtype);
                    if ("INITIAL_BUY".equals(subtype)) {
                        payOrder.setIsFirst(1);
                        payOrder.setErrMsg("首次通过家庭共享购买或获得对该订阅的访问权限");
                    } else if ("RESUBSCRIBE".equals(subtype)) {
                        payOrder.setIsFirst(0);
                        payOrder.setErrMsg("重新订阅或获得对同一订阅或同一订阅组内另一个订阅的访问权限");
                        payOrder.setUnsubscribe(0);
                    }
                    payOrderService.update(payOrder);

                case "DID_RENEW":

                    Long expiresDate = txInfo.getExpiresDate();
                    LocalDateTime expireTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(expiresDate),
                            ZoneId.systemDefault());
                    // 续费成功：延长会员到期时间
                    log.info("续费成功: originalTxId={}, newTxId={}, 到期时间={}",
                            originalTransactionId, transactionId, expireTime);
                    /**
                     * 续订，新增支付订单
                     * - originalTransactionId：续订前的订单，续订后订单的 originalTransactionId 不变
                     * 获取原用户支付订单
                     */
                    PayOrder newOrder = new PayOrder();
                    BeanUtils.copyProperties(payOrder, newOrder);
                    newOrder.setId(null);
                    String orderNo = "T" + System.currentTimeMillis();
                    newOrder.setOrderNo(orderNo);
                    newOrder.setIsFirst(0);
                    newOrder.setChannelOrderNo(transactionId);

                    newOrder.setExpireTime(expireTime);
                    Long signedDate = txInfo.getSignedDate();
                    newOrder.setPaySuccTime(
                            LocalDateTime.ofInstant(Instant.ofEpochMilli(signedDate), ZoneId.systemDefault()));
                    newOrder.setCreatedTime(LocalDateTime.now());
                    newOrder.setUpdatedTime(LocalDateTime.now());
                    newOrder.setExtra(JSONObject.toJSONString(txInfo));

                    // 如果subtype为BILLING_RECOVERY，则先前续订失败的过期订阅已成功续订
                    payOrder.setErrCode(subtype);
                    if ("BILLING_RECOVERY".equals(subtype)) {
                        payOrder.setUnsubscribe(0);
                        payOrder.setErrCode("先前续订失败的过期订阅【" + originalTransactionId + "】已成功续订");
                    }
                    newOrder.setBody("Apple 续订订单: " + txInfo.getTransactionReason());
                    payOrderService.save(newOrder);

                    userSubscriptionService.handleSuccessful(payOrder);
                    break;

                case "EXPIRED":
                    // 订阅到期（用户关闭自动续费且过期）
                    log.info("订阅到期: originalTxId={}", originalTransactionId);
                    // membershipOrderService.expireMembership(originalTransactionId);
                    payOrder.setUnsubscribe(1);
                    payOrder.setRefundSuccessTime(LocalDateTime.now());
                    /**
                     * 一种通知类型及其subtype，指示订阅已过期。
                     * 如果subtype是VOLUNTARY的，则订阅在用户禁用订阅续订后过期。
                     * 如果subtype是BILLING_RETRY，则订阅过期，因为计费重试期结束时没有成功计费事务。
                     * 如果subtype是PRICE_INCREASE，则订阅过期，因为客户不同意需要客户同意的价格上涨。
                     * 如果subtype是PRODUCT_NOT_FOR_SALE，则订阅过期，因为在订阅尝试续订时产品无法购买。
                     * 没有subtype的通知表示订阅因其他原因过期。
                     */
                    payOrder.setErrCode(subtype);
                    if ("VOLUNTARY".equals(subtype)) {
                        log.info("用户主动关闭自动续费，订阅过期: originalTxId={}", originalTransactionId);
                        payOrder.setErrMsg("用户主动关闭自动续费");
                    } else if ("BILLING_RETRY".equals(subtype)) {
                        log.info("计费重试期结束，订阅过期: originalTxId={}", originalTransactionId);
                        payOrder.setErrMsg("订阅过期，计费重试期结束时没有成功计费事务");
                    } else if ("PRICE_INCREASE".equals(subtype)) {
                        log.info("价格上涨，订阅过期: originalTxId={}", originalTransactionId);
                        payOrder.setErrMsg("订阅过期，客户不同意需要客户同意的价格上涨");
                    } else if ("PRODUCT_NOT_FOR_SALE".equals(subtype)) {
                        log.info("产品无法购买，订阅过期: originalTxId={}", originalTransactionId);
                        payOrder.setErrMsg("订阅过期，在订阅尝试续订时产品无法购买");
                    } else {
                        log.info("其他原因, 订阅过期: originalTxId={}, subtype={}", originalTransactionId, subtype);
                        payOrder.setErrCode("EXPIRED");
                        payOrder.setErrMsg("其他原因，订阅过期");
                    }
                    payOrderService.update(payOrder);
                    break;

                case "DID_FAIL_TO_RENEW":
                    // 一种通知类型及其subtype，指示订阅由于计费问题未能续订。订阅进入计费重试期。如果subtype为GRACE_PERIOD，则在宽限期内继续提供服务。如果subtype为空，则订阅不在宽限期内，您可以停止提供订阅服务。
                    // 续费失败，可给用户发通知提醒充值
                    log.info("续费失败: originalTxId={}", originalTransactionId);
                    // membershipOrderService.markRenewalFailed(originalTransactionId);
                    break;

                case "REFUND":
                    // 退款：撤销会员权益
                    log.info("退款通知: originalTxId={}", originalTransactionId);
                    // membershipOrderService.revokeMembership(originalTransactionId,
                    // transactionId);

                    payOrder.setIsRefund(1);
                    payOrder.setRefundSuccessTime(LocalDateTime.now());
                    payOrderService.update(payOrder);

                    UserSubscription userSubscriptionPlan = userSubscriptionService
                            .getByTidAndPlanId(payOrder.getTenantId(), payOrder.getGoodsId());
                    userSubscriptionPlan.setStatus(3);
                    userSubscriptionService.updateById(userSubscriptionPlan);

                    // if(payOrder.getCategory() == 1) {
                    // UserInfo userInfo = userInfoService.getById(payOrder.getUserId());
                    // userInfo.setMemberType(0);
                    // userInfo.setMemberExpireTime(LocalDateTime.now());
                    // userInfoService.update(userInfo);
                    // } else if(payOrder.getCategory() == 2) {
                    // UserSubscription userSubscriptionPlan =
                    // userSubscriptionService.getByUidAndPlanId(payOrder.getTenantId(),
                    // payOrder.getGoodsId());
                    // userSubscriptionPlan.setStatus(3);
                    // userSubscriptionPlanService.updateById(userSubscriptionPlan);
                    //
                    // }

                    break;

                case "DID_CHANGE_RENEWAL_STATUS":
                    /**
                     * 通知类型及其subtype，指示客户更改了订阅续订状态。
                     * 如果subtype为AUTO_RENEW_ENABLED，则客户重新启用订阅自动续订。
                     * 如果subtype为AUTO_RENEW_DISABLED，则客户禁用订阅自动续订，或客户请求退款后App Store禁用订阅自动续订。
                     */
                    if ("AUTO_RENEW_ENABLED".equals(subtype)) {
                        log.info("客户重新启用订阅自动续订: originalTxId={}， transactionId={}", originalTransactionId,
                                transactionId);
                    } else if ("AUTO_RENEW_DISABLED".equals(subtype)) {
                        log.info("客户禁用订阅自动续订: originalTxId={}， transactionId={}", originalTransactionId, transactionId);
                    } else {
                        log.info("其他原因: originalTxId={}, transactionId={}, subtype={}", originalTransactionId,
                                transactionId, subtype);
                    }

                    break;
                case "DID_CHANGE_RENEWAL_PREF":
                    /**
                     * 通知类型及其subtype，指示客户对其订阅计划进行了更改。
                     * 如果subtype是UPGRADE，则用户升级了订阅。升级立即生效，开始新的计费周期，用户将收到上一周期未使用部分的按比例退款。
                     * 如果subtype是DOWNGRADE，则客户降级了订阅。降级在下一个续订日期生效，不会影响当前活动的计划。
                     *
                     * 如果subtype为空，则用户将其续订首选项更改回当前订阅，从而有效地取消降级。
                     */
                    if ("UPGRADE".equals(subtype)) {
                        log.info("用户升级了订阅: originalTxId={}， transactionId={}", originalTransactionId, transactionId);
                    } else if ("DOWNGRADE".equals(subtype)) {
                        log.info("用户降级了订阅: originalTxId={}， transactionId={}", originalTransactionId, transactionId);
                    } else {
                        log.info("用户更改续订首选项: originalTxId={}， transactionId={}", originalTransactionId, transactionId);
                    }

                    PayOrder changeOrder = payOrderService
                            .getByOriginalAndTransactionIdAndGoodsCode(originalTransactionId, transactionId, productId);
                    if (changeOrder != null) {
                        changeOrder.setUnsubscribe(1);// 标记为已取消订阅，切换为别的套餐
                        changeOrder.setErrCode(subtype);
                        changeOrder.setErrMsg("用户更改续订套餐: " + subtype);
                        payOrderService.update(changeOrder);
                    }

                    break;
                default:
                    log.info("未处理的 Apple 通知: {}", notificationType);
            }
        } catch (Exception e) {
            e.printStackTrace();
            log.info("处理 Apple 通知失败", e);
        }
    }

    public <T> T decodeJws(String jws, Class<T> clazz) {
        if (jws == null) {
            return null;
        }
        try {
            String[] parts = jws.split("\\.");
            if (parts.length < 2) {
                return null;
            }
            // 第二段是 Base64URL 编码的 JSON payload
            byte[] decoded = Base64.getUrlDecoder().decode(parts[1]);
            return objectMapper.readValue(decoded, clazz);
        } catch (Exception e) {
            System.out.println("JWS 解码失败" + e.getMessage());
            return null;
        }
    }

    // //用户订阅成功后的处理逻辑
    // private void handleSuccessful(PayOrder payOrder) {
    //
    // /**
    // * 更新用户订阅计划状态
    // * 1、将用户订阅计划状态更新为已激活
    // * 2、给用户生成报告
    // */
    // userSubscriptionService.createSubscriptionOrder(payOrder);
    //
    // /**
    // * 更新会员状态
    // */
    // UserInfo userInfo = userInfoService.getById(payOrder.getUserId());
    // userInfo.setMemberType(payOrder.getGoodsId());
    //
    // /**
    // * 更新用户会员过期时间
    // * 1、如果当前会员未过期，则在当前会员过期时间上进行续费
    // * 2、如果当前会员已过期，则从当前时间开始续费
    // * 周期类型：monthly, quarterly, yearly
    // */
    // LocalDateTime now = LocalDateTime.now();
    // LocalDateTime memberExpireTime = userInfo.getMemberExpireTime();
    // if(memberExpireTime != null && memberExpireTime.isAfter(now)) {
    // now = memberExpireTime;
    // }
    // //ios苹果内购会传官方的订阅过期时间，这里就使用官方的过期时间
    // if("monthly".equalsIgnoreCase(payOrder.getPeriod())) {
    // userInfo.setMemberExpireTime(now.plusMonths(1));
    // } else if("quarterly".equalsIgnoreCase(payOrder.getPeriod())) {
    // userInfo.setMemberExpireTime(now.plusMonths(3));
    // } else if("yearly".equalsIgnoreCase(payOrder.getPeriod())) {
    // userInfo.setMemberExpireTime(now.plusYears(1));
    // }
    //
    // userInfoService.update(userInfo);
    //
    // }

}