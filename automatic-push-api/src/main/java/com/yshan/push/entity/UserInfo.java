package com.yshan.push.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import com.yshan.common.core.util.TenantTable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户表
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */

@Data
@TableName("tb_user_info")
@Schema(description = "用户表")
@EqualsAndHashCode(callSuper = true)
public class UserInfo extends Model<UserInfo> {
    private static final long serialVersionUID = 1L;

    /**
     * 唯一主键
     */
    @TableId
    @Schema(description = "唯一主键")
    private Long id;

    /**
     * 订阅人用户ID，系统预置源为0
     */
    @Schema(description = "订阅人用户ID，系统预置源为0")
    private Integer tenantId;

    /**
     * 用户登陆名
     */
    @Schema(description = "用户登陆名")
    private String username;

    /**
     * 客户账号
     */
    @Schema(description = "客户账号")
    private String accountNo;

    /**
     * 手机号
     */
    @Schema(description = "手机号")
    private String mobile;

    /**
     * 微信唯一 ID
     */
    @Schema(description = "微信唯一 ID")
    private String unionid;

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
     * 密码
     */
    @Schema(description = "密码")
    private String password;

    /**
     * 密码加盐
     */
    @Schema(description = "密码加盐")
    private String salt;

    /**
     * 会员类型，默认0非会员，1标准会员，2专业会员
     */
    @Schema(description = "会员类型，默认0非会员，1创作者，2专业，3工作室")
    private Integer memberType;

    /**
     * 会员到期时间
     */
    @Schema(description = "会员到期时间")
    private LocalDateTime memberExpireTime;

    /**
     * 登录类型
     */
    @Schema(description = "登录类型")
    private String loginType;

    /**
     * 积分
     */
    @Schema(description = "积分")
    private BigDecimal points;

    /**
     * 余额
     */
    @Schema(description = "余额")
    private BigDecimal balance;

    /**
     * 冻结金额
     */
    @Schema(description = "冻结金额")
    private BigDecimal unbalance;

    /**
     * 用户来源，1小程序2手机APP3公众号4pc5后台6邀请注册9自动注册
     */
    @Schema(description = "用户来源，1小程序2手机APP3公众号4pc5后台6邀请注册9自动注册")
    private Integer sourceId;

    /**
     * 会员状态，0未激活1已激活2已冻结
     */
    @Schema(description = "会员状态，0未激活1已激活2已冻结")
    private Integer status;

    /**
     * 用户设备ID
     */
    @Schema(description = "用户设备ID")
    private String cid;

    /**
     * 性别，默认0男1女
     */
    @Schema(description = "性别，默认0男1女")
    private Integer sex;

    /**
     * 年龄
     */
    @Schema(description = "年龄")
    private Integer age;

    /**
     * 生日
     */
    @Schema(description = "生日")
    private LocalDateTime birthdy;

    /**
     * 邮箱
     */
    @Schema(description = "邮箱")
    private String email;

    /**
     * 头像地址
     */
    @Schema(description = "头像地址")
    private String avatar;

    /**
     * 用户二维码地址
     */
    @Schema(description = "用户二维码地址")
    private String qrCode;

    /**
     * 注册IP
     */
    @Schema(description = "注册IP")
    private String registerip;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    private LocalDateTime updatedTime;

    /**
     * 删除标识;删除标识，0未删除1删除
     */
    @Schema(description = "删除标识;删除标识，0未删除1删除")
    private Integer deleteMark;

    
}
