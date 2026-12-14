package com.yshan.push.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 平台支持的发布平台枚举表
 */
@Data
@TableName("tb_channel_platform")
@Schema(description = "平台支持的发布平台枚举表")
@EqualsAndHashCode(callSuper = true)
public class ChannelPlatform extends Model<ChannelPlatform> {
    private static final long serialVersionUID = 1L;

    @TableId
    @Schema(description = "唯一主键")
    private Integer id;
    @Schema(description = "租户ID，平台级为0")
    private Integer tenantId;
    @Schema(description = "平台编码，与 tb_channel_account.platform_code 对齐")
    private String platformCode;
    @Schema(description = "平台名称")
    private String platformName;
    @Schema(description = "授权方式")
    private String authType;
    @Schema(description = "官方授权地址")
    private String authorizeUrl;
    @Schema(description = "官方换票地址")
    private String tokenUrl;
    @Schema(description = "官方解除授权地址")
    private String revokeUrl;
    @Schema(description = "默认授权范围")
    private String scope;
    @Schema(description = "是否必须 PKCE，1是0否")
    private Integer pkceRequired;
    @Schema(description = "对接状态，0授权框架已落地1仅登记")
    private Integer implStatus;
    @Schema(description = "排序")
    private Integer sortOrder;
    @Schema(description = "状态，0启用1停用")
    private Integer status;
    @Schema(description = "备注")
    private String remark;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    private Integer deleteMark;
}
