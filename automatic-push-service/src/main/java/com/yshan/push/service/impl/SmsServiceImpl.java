package com.yshan.push.service.impl;

import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yshan.common.core.util.R;
import com.yshan.common.core.util.UUIDUtils;
import com.yshan.push.dto.sms.SmsCLSendRequest;
import com.yshan.push.dto.sms.SmsCLSendResponse;
import com.yshan.push.service.AliyunSmsService;
import com.yshan.push.service.SmsService;
import com.yshan.push.utils.MD5Util;
import com.yshan.push.utils.chuanlan.SMSUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;

/**
 * 短信发送实现，从信号蜂巢移植；创蓝请求改用 Hutool，避免依赖额外 RestTemplate Bean。
 */
@Slf4j
@Service
public class SmsServiceImpl implements SmsService {

    @Value("${sms.chuanglan.account}")
    private String account;

    @Value("${sms.chuanglan.password}")
    private String password;

    @Value("${sms.chuanglan.url}")
    private String url;

    @Autowired
    private AliyunSmsService aliyunSmsService;

    @Override
    public R sendAliSms(String phoneNumber, String templateCode, String templateParams) {
        boolean isSucc = aliyunSmsService.sendSms(phoneNumber, templateCode, templateParams);
        if (isSucc) {
            log.info("阿里云短信发送成功");
            return R.ok("短信发送成功");
        }
        log.info("阿里云短信发送失败");
        return R.failed("短信发送失败");
    }

    @Override
    public R sendChuanglanSms(String phoneNumber, String templateCode, String[] params) {
        if (StringUtils.isAnyBlank(account, password, url)) {
            return R.failed("创蓝短信配置不完整");
        }
        JSONArray jsonArray = new JSONArray();
        if (params != null) {
            JSONObject paramsJson = new JSONObject();
            for (int i = 0; i < params.length; i++) {
                paramsJson.put("param" + (i + 1), params[i]);
            }
            jsonArray.add(paramsJson);
        }
        SmsCLSendResponse response = sendClSms(phoneNumber, templateCode, jsonArray);
        if (response == null || !"000000".equals(response.getCode())) {
            String err = response == null ? "无响应" : response.getErrorMsg();
            log.info("创蓝短信发送失败，错误信息：{}", err);
            return R.failed("短信发送失败，错误信息：" + err);
        }
        log.info("创蓝短信发送成功，短信ID：{}", response.getMsgId());
        return R.ok("短信发送成功");
    }

    private SmsCLSendResponse sendClSms(String phoneNumber, String templateId, JSONArray paramsJson) {
        SmsCLSendRequest smsSingleRequest = new SmsCLSendRequest();
        smsSingleRequest.setAccount(account);
        smsSingleRequest.setPassword(password);
        smsSingleRequest.setPhoneNumbers(phoneNumber);
        smsSingleRequest.setTemplateId(templateId);
        smsSingleRequest.setTemplateParamJson(paramsJson.toJSONString());
        smsSingleRequest.setReport("true");

        String md5Password = MD5Util.encode32(password);
        String timestamp = String.valueOf(System.currentTimeMillis() / 1000);
        String nonce = UUIDUtils.getUUID();
        String signature = SMSUtil.makeCLSmsSignature(md5Password, timestamp, nonce);
        log.debug("chuanglan signature prepared: {}", signature);

        String body = HttpRequest.post(url)
                .header("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .body(JSON.toJSONString(smsSingleRequest))
                .timeout(10000)
                .execute()
                .body();
        if (StringUtils.isBlank(body)) {
            return null;
        }
        return JSON.parseObject(body, SmsCLSendResponse.class);
    }
}
