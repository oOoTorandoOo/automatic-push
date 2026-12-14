package com.yshan.push.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import com.yshan.common.core.util.TenantTable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 平台账号绑定表
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */

@Data
@TableName("tb_channel_account")
@Schema(description = "平台账号绑定表")
@EqualsAndHashCode(callSuper = true)
public class ChannelAccount extends Model<ChannelAccount> {
    private static final long serialVersionUID = 1L;

    /**
     * 唯一主键
     */
    @TableId
    @Schema(description = "唯一主键")
    private Integer id;

    /**
     * 租户ID
     */
    @Schema(description = "租户ID")
    private Integer tenantId;

    /**
     * 用户ID
     */
    @Schema(description = "用户ID")
    private Integer userId;

    /**
     * 平台编码，如 x，ChannelTypeEnum中枚举值
     */
    @Schema(description = "平台编码")
    private String platformCode;

    /**
     * 平台侧用户ID
     */
    @Schema(description = "平台侧用户ID")
    private String platformUserId;

    /**
     * 平台用户名
     */
    @Schema(description = "平台用户名")
    private String platformUsername;
    /**
     * 平台用户展示名
     */
    @Schema(description = "平台用户展示名")
    private String platformNickname;

    /**
     * 平台头像地址
     */
    @Schema(description = "平台头像地址")
    private String avatarUrl;

    /**
     * 授权方式，默认oauth2
     */
    @Schema(description = "授权方式，默认oauth2")
    private String authType;
    /**
     * 第三方客户端ID（表结构无此列，仅内存/兼容使用，禁止写入 tb_channel_account）
     */
    @Schema(description = "第三方客户端ID")
    private String clientId;
    /**
     * 第三方客户端密钥（表结构无此列，仅内存/兼容使用，禁止写入 tb_channel_account）
     */
    @Schema(description = "第三方客户端密钥")
    private String clientSecret;

    /**
     * 访问令牌密文，仅服务端加密存储，不下发前端
     */
    @Schema(description = "访问令牌密文，仅服务端加密存储，不下发前端")
    private String accessTokenEnc;

    /**
     * 刷新令牌密文，仅服务端加密存储，不下发前端
     */
    @Schema(description = "刷新令牌密文，仅服务端加密存储，不下发前端")
    private String refreshTokenEnc;

    /**
     * 访问令牌过期时间
     */
    @Schema(description = "访问令牌过期时间")
    private LocalDateTime tokenExpireTime;

    /**
     * 授权范围
     */
    @Schema(description = "授权范围")
    private String scope;

    /**
     * 最近一次成功授权时间
     */
    @Schema(description = "最近一次成功授权时间")
    private LocalDateTime authorizedTime;

    /**
     * 状态，0正常1授权失效2已解绑
     */
    @Schema(description = "状态，0正常1授权失效2已解绑")
    private Integer status;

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
     * 删除标识，0未删除1删除
     */
    @Schema(description = "删除标识，0未删除1删除")
    private Integer deleteMark;

    
}
