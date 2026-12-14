package com.yshan.push.assets.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 租户订阅的RSS源关系表
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */

@Data
@TableName("tb_user_content_source")
@Schema(description = "租户订阅的RSS源关系表")
@EqualsAndHashCode(callSuper = true)
public class UserContentSource extends Model<UserContentSource> {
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
     * 内容源ID，对应tb_content_source表id
     */
    @Schema(description = "内容源ID，对应tb_content_source表id")
    private Integer sourceId;

    /**
     * 内容源名称
     */
    @Schema(description = "内容源名称")
    private String sourceName;

    /**
     * 源地址
     */
    @Schema(description = "源地址")
    private String sourceUrl;

    /**
     * 状态，0启用1停用
     */
    @Schema(description = "状态，0启用1停用")
    private Integer status;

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
