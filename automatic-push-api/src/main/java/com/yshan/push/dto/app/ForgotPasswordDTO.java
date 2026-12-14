package com.yshan.push.dto.app;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "忘记密码/短信重置密码")
public class ForgotPasswordDTO {

    @Schema(description = "手机号")
    private String mobile;

    @Schema(description = "短信验证码")
    private String mobileCode;

    @Schema(description = "新密码")
    private String password;
}
