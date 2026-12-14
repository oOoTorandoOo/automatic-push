package com.yshan.push.dto.apple;

import lombok.Data;

// 简单的用户信息实体类
@Data
public class AppleUserClaims {
    private String userId; // sub
    private String email;
    private Boolean emailVerified;
    private String nickname; // auth_time

}