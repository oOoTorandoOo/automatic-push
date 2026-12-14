package com.yshan.push.controller.api;

import cn.hutool.core.util.StrUtil;
import com.yshan.common.core.constant.CacheConstants;
import com.yshan.common.core.constant.SecurityConstants;
import com.yshan.common.core.util.R;
import com.yshan.common.security.annotation.Inner;
import com.yshan.push.constants.RedisConstants;
import com.yshan.push.dto.sms.ImageCaptcha;
import com.yshan.push.service.AppMobileService;
import com.yshan.push.service.RedisService;
import com.yshan.push.service.VariableConfigService;
import io.springboot.captcha.ArithmeticCaptcha;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;

/**
 * 手机验证码，从信号蜂巢移植。
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/appmobile")
@Tag(description = "mobile", name = "手机管理模块")
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class AppMobileController {

    private static final Integer DEFAULT_IMAGE_WIDTH = 100;
    private static final Integer DEFAULT_IMAGE_HEIGHT = 40;

    private final AppMobileService appMobileService;
    private final VariableConfigService variableConfigService;
    private final RedisService redisService;

    @Inner(value = false)
    @GetMapping("/{mobile}")
    public R sendSmsCode(@PathVariable String mobile) {
        String sendMsgType = variableConfigService.getByCode("SEND_SMS_TYPE");
        int type = 0;
        if ("chuanglan".equals(sendMsgType)) {
            type = 1;
        }
        return appMobileService.sendSmsCode(mobile, type);
    }

    @Inner(value = false)
    @PostMapping("/sendSms")
    public R sendSmsCode(@RequestBody ImageCaptcha param) {
        String redisKey = RedisConstants.PUSH_PRE + CacheConstants.DEFAULT_CODE_KEY + param.getRandomStr();
        String codeObj = redisService.get(redisKey, String.class);
        if (StrUtil.isBlank(codeObj) || !codeObj.equals(param.getCode())) {
            log.info("图形验证码错误:{}，服务器验证码：{}，前端验证码：{}", param.getMobile(), codeObj, param.getCode());
            return R.failed("图形验证码错误");
        }
        String sendMsgType = variableConfigService.getByCode("SEND_SMS_TYPE");
        int type = 0;
        if ("chuanglan".equals(sendMsgType)) {
            type = 1;
        }
        return appMobileService.sendSmsCode(param.getMobile(), type);
    }

    @Inner(value = false)
    @SneakyThrows
    @GetMapping("/image")
    public void image(String randomStr, HttpServletResponse response) {
        ArithmeticCaptcha captcha = new ArithmeticCaptcha(DEFAULT_IMAGE_WIDTH, DEFAULT_IMAGE_HEIGHT);
        String result = captcha.text();
        log.info("验证码: {}", result);
        String redisKey = RedisConstants.PUSH_PRE + CacheConstants.DEFAULT_CODE_KEY + randomStr;
        redisService.add(redisKey, SecurityConstants.CODE_TIME * 5, result);
        captcha.out(response.getOutputStream());
    }
}
