package com.yshan.push.assets.vo;

import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AssetAuthorVo {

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

}
