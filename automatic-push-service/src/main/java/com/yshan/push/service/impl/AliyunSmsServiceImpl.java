package com.yshan.push.service.impl;

import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.dysmsapi20170525.models.SendSmsResponse;
import com.aliyun.teaopenapi.models.Config;
import com.aliyun.teautil.models.RuntimeOptions;
import com.yshan.push.service.AliyunSmsService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;

/**
 * 阿里云短信实现，从信号蜂巢移植。配置缺失时不初始化客户端，避免启动失败。
 */
@Slf4j
@Service
public class AliyunSmsServiceImpl implements AliyunSmsService {

    @Value("${aliyun.sms.accessKeyId:}")
    private String accessKeyId;

    @Value("${aliyun.sms.accessKeySecret:}")
    private String accessKeySecret;

    @Value("${aliyun.sms.endpoint:dysmsapi.aliyuncs.com}")
    private String endpoint;

    @Value("${aliyun.sms.signName:}")
    private String signName;

    private Client client;

    @PostConstruct
    public void init() {
        if (StringUtils.isAnyBlank(accessKeyId, accessKeySecret, endpoint)) {
            log.warn("阿里云短信配置不完整，发送能力暂不可用");
            return;
        }
        Config config = new Config()
                .setAccessKeyId(accessKeyId)
                .setAccessKeySecret(accessKeySecret)
                .setEndpoint(endpoint);
        try {
            client = new Client(config);
        } catch (Exception e) {
            log.error("阿里云短信服务初始化失败", e);
        }
    }

    @Override
    public boolean sendSms(String phone, String templateCode, String templateParam) {
        if (client == null) {
            log.warn("阿里云短信客户端未初始化，无法发送");
            return false;
        }
        SendSmsRequest sendSmsRequest = new SendSmsRequest()
                .setSignName(signName)
                .setTemplateCode(templateCode)
                .setPhoneNumbers(phone);
        if (StringUtils.isNotBlank(templateParam)) {
            sendSmsRequest.setTemplateParam(templateParam);
        }
        RuntimeOptions runtime = new RuntimeOptions();
        try {
            SendSmsResponse sendSmsResponse = client.sendSmsWithOptions(sendSmsRequest, runtime);
            log.info("阿里云短信接口返回：{}", new com.google.gson.Gson().toJson(sendSmsResponse));
            if (!"OK".equals(sendSmsResponse.getBody().getCode())) {
                log.info("短信发送失败:{}", sendSmsResponse.getBody().getMessage());
                return false;
            }
            return true;
        } catch (Exception error) {
            log.info("短信发送失败:{}", error.getMessage());
            return false;
        }
    }
}
