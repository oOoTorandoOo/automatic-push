package com.yshan.push.service;

/**
 * 阿里云短信发送，从信号蜂巢移植。
 */
public interface AliyunSmsService {

    boolean sendSms(String phone, String templateCode, String templateParam);
}
