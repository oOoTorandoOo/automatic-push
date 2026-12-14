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
 * 发布尝试表
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */

@Data
@TableName("tb_publish_attempt")
@Schema(description = "发布尝试表")
@EqualsAndHashCode(callSuper = true)
public class PublishAttempt extends Model<PublishAttempt> {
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
     * 发布任务ID
     */
    @Schema(description = "发布任务ID")
    private Integer jobId;

    /**
     * 平台编码
     */
    @Schema(description = "平台编码")
    private String platformCode;

    /**
     * 尝试序号，从1开始
     */
    @Schema(description = "尝试序号，从1开始")
    private Integer attemptNo;

    /**
     * 结果，0成功1失败
     */
    @Schema(description = "结果，0成功1失败")
    private Integer status;

    /**
     * 平台或内部结果码
     */
    @Schema(description = "平台或内部结果码")
    private String resultCode;

    /**
     * 失败原因
     */
    @Schema(description = "失败原因")
    private String errorMessage;

    /**
     * 响应摘要，不含密钥
     */
    @Schema(description = "响应摘要，不含密钥")
    private String responseSummary;

    /**
     * 本次尝试开始时间
     */
    @Schema(description = "本次尝试开始时间")
    private LocalDateTime startedTime;

    /**
     * 本次尝试结束时间
     */
    @Schema(description = "本次尝试结束时间")
    private LocalDateTime finishedTime;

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
