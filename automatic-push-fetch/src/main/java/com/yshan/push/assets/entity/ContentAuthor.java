package com.yshan.push.assets.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * x平台用户表
 *
 * @author Liuzl
 * @date 2026-12-07 10:45:52
 */

@Data
@TableName("tb_content_author")
@Schema(description = "x平台用户表")
@EqualsAndHashCode(callSuper = true)
public class ContentAuthor extends Model<ContentAuthor> {
    private static final long serialVersionUID = 1L;

    /**
     * 唯一主键
     */
    @TableId
    @Schema(description = "唯一主键")
    private Integer id;

    /**
     * 用户在对应平台的用户ID
     */
    @Schema(description = "用户在对应平台的用户ID")
    private String authorId;

    /**
     * 用户名
     */
    @Schema(description = "用户名")
    private String username;

    /**
     * 显示名称
     */
    @Schema(description = "显示名称")
    private String displayName;

    /**
     * 平台类型，如x, douyin
     */
    @Schema(description = "平台类型，如x, douyin")
    private String plateformType;

    /**
     * 收藏数
     */
    @Schema(description = "收藏数")
    private Integer favouritesCount;

    /**
     * 关注数
     */
    @Schema(description = "关注数")
    private Integer followingsCount;

    /**
     * 被关注数
     */
    @Schema(description = "被关注数")
    private Integer followersCount;

    /**
     * 帖文数
     */
    @Schema(description = "帖文数")
    private Integer tweesCount;

    /**
     * 多媒体素材数量
     */
    @Schema(description = "多媒体素材数量")
    private Integer mediaCount;

    /**
     * 是否受保护的
     */
    @Schema(description = "是否受保护的")
    private Integer isProtected;

    /**
     * 地区
     */
    @Schema(description = "地区")
    private String location;

    /**
     * 状态，1有效0无效
     */
    @Schema(description = "状态，1有效0无效")
    private Integer status;

    /**
     * 用户头像链接
     */
    @Schema(description = "用户头像链接")
    private String profileImageUrl;

    /**
     * 是否认证, 1是，0否
     */
    @Schema(description = "是否认证, 1是，0否")
    private Integer verified;

    /**
     * 作者简介
     */
    @Schema(description = "作者简介")
    private String description;

    /**
     * 用户创建时间
     */
    @Schema(description = "用户创建时间")
    private LocalDateTime createdAt;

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
