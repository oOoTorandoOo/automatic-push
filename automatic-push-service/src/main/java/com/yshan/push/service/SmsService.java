package com.yshan.push.service;

import com.yshan.common.core.util.R;

/**
 * 短信网关，从信号蜂巢移植。
 */
public interface SmsService {

    R sendAliSms(String phoneNumber, String templateCode, String templateParams);

    R sendChuanglanSms(String phoneNumber, String templateCode, String[] params);
}
