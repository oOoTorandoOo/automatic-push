package com.yshan.push.service.impl;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.StringPool;
import com.yshan.common.core.constant.SecurityConstants;
import com.yshan.common.core.constant.enums.LoginTypeEnum;
import com.yshan.common.core.exception.ErrorCodes;
import com.yshan.common.core.util.MsgUtils;
import com.yshan.common.core.util.R;
import com.yshan.push.constants.RedisConstants;
import com.yshan.push.service.AppMobileService;
import com.yshan.push.service.RedisService;
import com.yshan.push.service.SmsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 手机登录验证码，从信号蜂巢移植。
 */
@Slf4j
@Service
public class AppMobileServiceImpl implements AppMobileService {

    @Value("${sms.chuanglan.vcode-template-id}")
    private String templateId;

    @Value("${aliyun.sms.vcode-template-id}")
    private String aliTemplateId;

    @Autowired
    private SmsService smsService;

    @Autowired
    private RedisService redisService;

    @Override
    public R<Boolean> sendSmsCode(String mobile, int type) {
        String redisKey = RedisConstants.PUSH_PRE + "vcode:"
                + LoginTypeEnum.APPSMS.getType() + StringPool.AT + mobile;
        String codeObj = redisService.get(redisKey, String.class);
        if (StrUtil.isNotBlank(codeObj)) {
            log.info("手机号验证码未过期:{}，{}", mobile, codeObj);
            return R.ok(Boolean.FALSE, MsgUtils.getMessage(ErrorCodes.SYS_APP_SMS_OFTEN));
        }

        String code = RandomUtil.randomNumbers(Integer.parseInt(SecurityConstants.CODE_SIZE));
        R result;
        if (type == 1) {
            String[] params = { code };
            result = smsService.sendChuanglanSms(mobile, templateId, params);
        } else {
            Map<String, String> params = new HashMap<>();
            params.put("code", code);
            result = smsService.sendAliSms(mobile, aliTemplateId, JSONObject.toJSONString(params));
        }

        if (result.getCode() == 0) {
            log.info("手机号生成验证码成功:{},{}", mobile, code);
            redisService.add(redisKey, SecurityConstants.CODE_TIME, code);
            return R.ok(Boolean.TRUE, "");
        }
        log.info("手机号生成验证码失败:{},{}", mobile, result.getMsg());
        return R.failed(result.getMsg());
    }
}
