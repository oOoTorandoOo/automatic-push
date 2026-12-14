package com.yshan.push.controller.api;

import com.yshan.common.core.util.R;
import com.yshan.common.security.annotation.Inner;
import com.yshan.push.dto.app.ForgotPasswordDTO;
import com.yshan.push.service.UserInfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 登录辅助接口。账号登录走独立认证服务 /auth/oauth2/token；此处提供忘记密码。
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/login")
@Tag(description = "login", name = "登录辅助")
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class LoginController {

    private final UserInfoService userInfoService;

    @Inner(value = false)
    @Operation(summary = "短信验证码重置密码")
    @PostMapping("/forgotPassword")
    public R forgotPassword(@RequestBody ForgotPasswordDTO dto) {
        return userInfoService.forgotPassword(dto);
    }
}
