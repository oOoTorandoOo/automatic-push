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
 * 发布任务表
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */

@Data
@TableName("tb_publish_job")
@Schema(description = "发布任务表")
@EqualsAndHashCode(callSuper = true)
public class PublishJob extends Model<PublishJob> {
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
     * 平台编码，冗余便于查询
     */
    @Schema(description = "平台编码，冗余便于查询")
    private String platformCode;

    /**
     * 实际发送正文快照
     */
    @Schema(description = "实际发送正文快照")
    private String contentSnapshot;

    /**
     * 发送正文指纹，用于发布前近似查重
     */
    @Schema(description = "发送正文指纹，用于发布前近似查重")
    private String contentHash;

    /**
     * 发布方式，1立即2定时
     */
    @Schema(description = "发布方式，1立即2定时")
    private Integer publishType;

    /**
     * 计划发布时间，库内使用UTC，展示按租户时区
     */
    @Schema(description = "计划发布时间，库内使用UTC，展示按租户时区")
    private LocalDateTime scheduledTime;

    /**
     * 状态，0待发布1发布中2成功3失败4已取消5死信
     */
    @Schema(description = "状态，0待发布1发布中2成功3失败4已取消5死信")
    private Integer status;

    /**
     * 已重试次数
     */
    @Schema(description = "已重试次数")
    private Integer retryCount;

    /**
     * 最大重试次数
     */
    @Schema(description = "最大重试次数")
    private Integer maxRetry;

    /**
     * 实际发布成功时间
     */
    @Schema(description = "实际发布成功时间")
    private LocalDateTime publishedTime;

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
