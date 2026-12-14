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
 * 内容溯源表
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */

@Data
@TableName("tb_content_lineage")
@Schema(description = "内容溯源表")
@EqualsAndHashCode(callSuper = true)
public class ContentLineage extends Model<ContentLineage> {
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
     * 草稿ID
     */
    @Schema(description = "草稿ID")
    private Integer draftId;

    /**
     * 素材ID快照，无素材为0
     */
    @Schema(description = "素材ID快照，无素材为0")
    private Integer ingestItemId;

    /**
     * 素材出处链接快照
     */
    @Schema(description = "素材出处链接快照")
    private String sourceUrl;

    /**
     * 素材标题快照
     */
    @Schema(description = "素材标题快照")
    private String sourceTitle;

    /**
     * 提示词摘要快照
     */
    @Schema(description = "提示词摘要快照")
    private String promptSummary;

    /**
     * 所用模型快照
     */
    @Schema(description = "所用模型快照")
    private String aiModel;

    /**
     * 确认人用户ID
     */
    @Schema(description = "确认人用户ID")
    private Integer confirmedBy;

    /**
     * 确认时间
     */
    @Schema(description = "确认时间")
    private LocalDateTime confirmedTime;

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
