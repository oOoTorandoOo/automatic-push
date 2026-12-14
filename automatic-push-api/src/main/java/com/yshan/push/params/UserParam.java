package com.yshan.push.params;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class UserParam {
    /**
     * 用户登陆名
     */
    @Schema(description = "用户登陆名")
    private String username;

    /**
     * 投资者账号
     */
    @Schema(description = "投资者账号")
    private String accountNo;

    /**
     * 手机号
     */
    @Schema(description = "手机号")
    private String mobile;
    /**
     * 部门id
     */
    @Schema(description = "部门id")
    private Integer departId;
    /**
     * 员工编号
     */
    @Schema(description = "员工编号")
    private String employeeNo;

    /**
     * 微信openid
     */
    @Schema(description = "微信openid")
    private String openid;

    /**
     * 昵称
     */
    @Schema(description = "昵称")
    private String nickname;

    /**
     * 会员类型，默认0非会员，1普通会员，2vip
     */
    @Schema(description = "会员类型，默认0非会员，1普通会员，2vip")
    private Integer memberType;

}
