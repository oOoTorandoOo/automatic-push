/**
 * @项目名称:
 * @文件名称: ${model}Service 版本号：1.0
 * @创建日期: ${ctime}
 * <p>
 * Copyrights © 2021 瑜山网络 All rights reserved.
 * <p>
 * 注意：本内容仅限于瑜山网络科技有限公司技术内部传阅，禁止外泄以及用于其他的商业目的。
 */
package com.yshan.push.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.yshan.common.core.util.R;
import com.yshan.common.core.service.impl.BaseServiceImpl;
import com.yshan.push.entity.Plan;
import com.yshan.push.entity.UserSubscription;
import com.yshan.push.mapper.UserSubscriptionMapper;
import com.yshan.push.service.*;
import com.yshan.push.entity.PayOrder;
import com.yshan.push.entity.UserInfo;
import com.yshan.push.params.TradeOrderParam;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 订阅表
 *
 * @author Liuzl
 * @date 2026-11-23 16:46:50
 */
@Slf4j
@Service
public class UserSubscriptionServiceImpl extends BaseServiceImpl<UserSubscriptionMapper, UserSubscription> implements UserSubscriptionService {

    @Autowired
    private UserSubscriptionMapper userSubscriptionMapper;
    @Autowired
    private PlanService planService;
    @Autowired
    private VariableConfigService variableConfigService;
    @Autowired
    private SmsService smsService;
    @Autowired
    private UserInfoService userInfoService;

    @Override
    public boolean create(UserSubscription record) {
        return this.save(record);
    }

    @Override
    public boolean update(UserSubscription record) {
        return this.updateById(record);
    }

    @Override
    public int deleteById(Long id) {
        return userSubscriptionMapper.delete(new LambdaQueryWrapper<UserSubscription>()
                .eq(UserSubscription::getDeleteMark, 1));
    }

    @Override
    public void deleteAll(List<Long> ids) {
        for (Long id : ids) {
            deleteById(id);
        }
    }

    @Override
    public UserSubscription getByProperty(String property, Object value) {
        return this.getOne(new LambdaQueryWrapper<UserSubscription>()
                .eq(UserSubscription::getDeleteMark, 0)
        );
    }

    @Override
    public UserSubscription getByTidAndPlanId(int tenantId, int planId) {
        return this.getOne(new LambdaQueryWrapper<UserSubscription>()
                .eq(UserSubscription::getDeleteMark, 0)
                .eq(UserSubscription::getTenantId, tenantId)
                .eq(UserSubscription::getPlanId, planId)
        );
    }

    //用户订阅成功后的处理逻辑
    @Override
    public void handleSuccessful(PayOrder payOrder) {

        /**
         * 创建用户订阅记录
         */
        createSubscriptionOrder(payOrder);

        /**
         * 更新会员状态
         */
        UserInfo userInfo = userInfoService.getById(payOrder.getUserId());
        Plan plan = planService.getByPlanCode(payOrder.getGoodsCode());
        userInfo.setMemberType(plan.getPlanType());

        /**
         * 更新用户会员过期时间
         * 1、如果当前会员未过期，则在当前会员过期时间上进行续费
         * 2、如果当前会员已过期，则从当前时间开始续费
         * 周期类型：monthly, quarterly, yearly
         */
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime memberExpireTime = userInfo.getMemberExpireTime();
        if(memberExpireTime != null && memberExpireTime.isAfter(now)) {
            now = memberExpireTime;
        }
        //ios苹果内购会传官方的订阅过期时间，这里就使用官方的过期时间
        if(plan.getPeriodType() == 1) {
            userInfo.setMemberExpireTime(now.plusMonths(1));
        } else if(plan.getPeriodType() == 2) {
            userInfo.setMemberExpireTime(now.plusYears(1));
        }

        userInfoService.update(userInfo);

    }

    /**
     * 创建订阅套餐订单
     * 用户预支付时候，会把套餐相关信息保存到payOrder表的extra字段中，创建订单时从extra字段中获取相关信息
     *
     * @param payOrder
     * @return
     */
    @Override
    public R createSubscriptionOrder(PayOrder payOrder) {

        boolean isExist = true;

        try {

            UserSubscription userSubscriptionPlan = getByTidAndPlanId(payOrder.getTenantId(), payOrder.getGoodsId());
            LocalDateTime startTime = null;
            if (userSubscriptionPlan == null) {
                //不存在订阅记录，说明是首次购买
                isExist = false;
                userSubscriptionPlan = new UserSubscription();
                userSubscriptionPlan.setTenantId(payOrder.getTenantId());
                userSubscriptionPlan.setPlanId(payOrder.getGoodsId());

                userSubscriptionPlan.setAutoRenew(0);
                userSubscriptionPlan.setStatus(1);
                startTime = payOrder.getPaySuccTime();
                userSubscriptionPlan.setStartTime(startTime);
            } else {

                log.info("用户已存在订阅套餐，订阅记录为：{}", JSONObject.toJSONString(userSubscriptionPlan));
                /**
                 * 存在订阅记录，说明是续购或升级套餐
                 *
                 * 这里有可能是创作者升级到专业版套餐，或者月付升级成年付套餐
                 * 也有可能是创作者从专业版套餐降级到基础版套餐
                 *
                 * 如果是降级套餐，需要判断当前套餐是否过期，如果未过期，则不能降级
                 *
                 */
                TradeOrderParam param = JSONObject.parseObject(payOrder.getExtra(), TradeOrderParam.class);
                Plan plan = planService.getByPlanCode(payOrder.getGoodsCode());

                if(param.getPlanType() < plan.getPlanType()) {
                    //降级套餐
                    if (userSubscriptionPlan.getEndTime() != null && payOrder.getPaySuccTime().isBefore(userSubscriptionPlan.getEndTime())) {
                        //当前套餐未过期，不能降级
                        log.info("用户订阅套餐降级时，当前套餐未过期，不能降级，param={}", JSONObject.toJSONString(param));
                        return R.failed("当前套餐未过期，不能降级");
                    }
                }

                //判断订阅是否过期
                if (userSubscriptionPlan.getEndTime() != null && payOrder.getPaySuccTime().isAfter(userSubscriptionPlan.getEndTime())) {
                    //订阅已过期，续购时间从当前时间开始计算
                    startTime = payOrder.getPaySuccTime();
                } else {

                    //如果是套餐升级，则时间从当前时间开始计算
                    if(plan.getPlanType() < param.getPlanType()) {
                        startTime = payOrder.getPaySuccTime();
                    } else {
                        //订阅未过期，续购时间从结束时间开始计算
                        startTime = userSubscriptionPlan.getEndTime();
                    }
                }
            }

            Plan plan = planService.getByPlanCode(payOrder.getGoodsCode());
            //计算结束时间
            LocalDateTime endTime = null;//订阅结束时间
            if (plan.getPeriodType() == 1) {
                endTime = startTime.plusMonths(1);
            } else if (plan.getPeriodType() == 2) {
                endTime = startTime.plusYears(1);
            }
            userSubscriptionPlan.setEndTime(endTime.withHour(23).withMinute(59).withSecond(59).withNano(0));
            userSubscriptionPlan.setUpdatedTime(LocalDateTime.now());
            //保存订阅记录
            if (isExist) {
                updateById(userSubscriptionPlan);
            } else {
                save(userSubscriptionPlan);
            }

            /**
             * 发送短信通知用户
             */
            //发送短信提醒用户报告已经推送成功，
            String templateCode = variableConfigService.getByCode("PUSH_PAY_SMS_ALI_TEMPLATE_CODE");
            String cpContent = variableConfigService.getByCode("PUSH_PAY_NOTIFY_MSG" );
            sendNotifyMessage(payOrder.getUserId(), templateCode, cpContent, true);

            return R.ok("订阅套餐订单支付成功，生成订阅订单");

        } catch (Exception e) {
            e.printStackTrace();
            log.info("创建订阅套餐订单失败，param={}, 错误信息：{}", JSONObject.toJSONString(payOrder), e.getMessage());
            return R.failed("创建订阅套餐订单失败");
        }

    }

    public R sendNotifyMessage(long userId, String templateCode, String cpContent,  boolean isSendMsg) {

        try {
            UserInfo userInfo = userInfoService.getById(userId);
            if(userInfo == null) {
                log.info("-------用户不存在:{}", userInfo.getId());
                return R.failed("用户不存在");
            }

            if(StringUtils.isNotBlank(userInfo.getMobile())) {
                if(isSendMsg) {
//                    smsService.sendChuanglanSms(userInfo.getMobile(), templateCode, null); // 发送创蓝短信
                    smsService.sendAliSms(userInfo.getMobile(), templateCode, "");//发送阿里云短信
                }
            }

            return R.ok("信息发送成功");
        } catch (Exception e) {
            e.printStackTrace();
            return R.failed("信息发送异常:{}", e.getMessage());
        }

    }


}
