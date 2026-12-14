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
 * 用户草稿表
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */

@Data
@TableName("tb_user_draft")
@Schema(description = "用户草稿表")
@EqualsAndHashCode(callSuper = true)
public class UserDraft extends Model<UserDraft> {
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
     * 素材ID,对应tb_content_assets表的id
     */
    @Schema(description = "素材ID,对应tb_content_assets表的id")
    private Integer assetsId;

    /**
     * 草稿标题
     */
    @Schema(description = "草稿标题")
    private String title;

    /**
     * 草稿正文，须为原创表述，禁止原文贴上
     */
    @Schema(description = "草稿正文，须为原创表述，禁止原文贴上")
    private String body;

    /**
     * 正文指纹，用于近似查重
     */
    @Schema(description = "正文指纹，用于近似查重")
    private String contentHash;

    /**
     * 目标语种，与界面语言分开
     */
    @Schema(description = "目标语种，与界面语言分开")
    private String targetLang;

    /**
     * 人设/口吻，MVP 用字段预留，模板表二期再拆
     */
    @Schema(description = "人设/口吻，MVP 用字段预留，模板表二期再拆")
    private String persona;

    /**
     * 状态，0已生成1已润色2已确认3已排期4已发布5已取消
     */
    @Schema(description = "状态，0已生成1已润色2已确认3已排期4已发布5已取消")
    private Integer status;

    /**
     * 生成提示词摘要，供合规留痕
     */
    @Schema(description = "生成提示词摘要，供合规留痕")
    private String aiPromptSummary;

    /**
     * 生成所用模型标识
     */
    @Schema(description = "生成所用模型标识")
    private String aiModel;

    /**
     * 人工确认人用户ID，未确认为0
     */
    @Schema(description = "人工确认人用户ID，未确认为0")
    private Integer confirmedBy;

    /**
     * 人工确认时间，未确认不得进入发布队列
     */
    @Schema(description = "人工确认时间，未确认不得进入发布队列")
    private LocalDateTime confirmedTime;

    /**
     * 创建人用户ID
     */
    @Schema(description = "创建人用户ID")
    private Integer createdBy;
    //是否公开
    @Schema(description = "是否公开")
    private Integer isPublic;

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
