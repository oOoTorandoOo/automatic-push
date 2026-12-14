package com.yshan.push.service;

import com.yshan.common.core.util.R;

/**
 * 手机验证码，从信号蜂巢移植。
 */
public interface AppMobileService {

    R<Boolean> sendSmsCode(String mobile, int type);
}
