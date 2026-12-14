package com.yshan.push.assets.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 文章素材表
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */

@Data
@TableName("tb_content_assets")
@Schema(description = "文章素材表")
@EqualsAndHashCode(callSuper = true)
public class ContentAssets extends Model<ContentAssets> {
    private static final long serialVersionUID = 1L;

    /**
     * 唯一主键
     */
    @TableId
    @Schema(description = "唯一主键")
    private Integer id;

    /**
     * 内容源ID，对应tb_content_source表id，如果为0，表示用户自己创建的素材
     */
    @Schema(description = "内容源ID，对应tb_content_source表id，如果为0，表示用户自己创建的素材")
    private Integer sourceId;

    /**
     * 源内唯一标识，如RSS guid或原文URL摘要
     */
    @Schema(description = "源内唯一标识，如RSS guid或原文URL摘要")
    private String itemUid;
    /**
     * 素材类型，1 x帖文，2 文章
     */
    @Schema(description = "素材类型，1 x帖文，2 文章")
    private Integer type;

    /**
     * 正文指纹，用于租户内去重
     */
    @Schema(description = "正文指纹，用于租户内去重")
    private String contentHash;

    /**
     * 标题
     */
    @Schema(description = "标题")
    private String title;

    /**
     * 摘要
     */
    @Schema(description = "摘要")
    private String summary;

    /**
     * 翻译后的正文
     */
    @Schema(description = "翻译后的正文")
    private String content;

    /**
     * 原文正文
     */
    @Schema(description = "原文正文")
    private String orginl;

    /**
     * 原文链接，必须保留出处
     */
    @Schema(description = "原文链接，必须保留出处")
    private String sourceUrl;

    /**
     * 原文作者ID
     */
    @Schema(description = "原文作者ID")
    private String authorId;
    /**
     * 原文作者或来源名称
     */
    @Schema(description = "原文作者或来源名称")
    private String authorName;

    /**
     * 原文语种
     */
    @Schema(description = "原文语种")
    private String language;

    /**
     * 标签，逗号分隔，MVP 简易存储
     */
    @Schema(description = "标签，逗号分隔，MVP 简易存储")
    private String tags;
    /**
     * 回复数
     */
    @Schema(description = "回复数")
    private Integer replyCount;
    /**
     * 点赞数
     */
    @Schema(description = "点赞数")
    private Integer likeCount;
    /**
     * 转发数
     */
    @Schema(description = "转发数")
    private Integer retweetCount;

    /**
     * 内容类型, markdown,rich,html,sound,video,RSS等等
     */
    @Schema(description = "内容类型,markdown,rich,html,sound,video,RSS等等")
    private String contentType;

    /**
     * 原文发布时间，用于时效过滤
     */
    @Schema(description = "原文发布时间，用于时效过滤")
    private LocalDateTime publishedTime;

    /**
     * 采集入库时间
     */
    @Schema(description = "采集入库时间")
    private LocalDateTime fetchedTime;

    /**
     * 状态，1有效2无效
     */
    @Schema(description = "状态，1有效2无效")
    private Integer status;

    /**
     * 创建素材的租户ID
     */
    @Schema(description = "创建素材的租户ID")
    private Integer tenantId;

    /**
     * 创建人用户ID
     */
    @Schema(description = "创建人用户ID")
    private Integer createdBy;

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
