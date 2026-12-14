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
 * 任务发布的平台表，一对多
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */

@Data
@TableName("tb_publish_platform")
@Schema(description = "任务发布的平台表，一对多")
@EqualsAndHashCode(callSuper = true)
public class PublishPlatform extends Model<PublishPlatform> {
    private static final long serialVersionUID = 1L;

    /**
     * 唯一主键
     */
    @TableId
    @Schema(description = "唯一主键")
    private Integer id;

    /**
     * job ID
     */
    @Schema(description = "job ID")
    private Integer jobId;

    /**
     * 草稿ID
     */
    @Schema(description = "草稿ID")
    private Integer draftId;

    /**
     * 平台编码
     */
    @Schema(description = "平台编码")
    private String platformCode;

    /**
     * 发布目标平台账号ID，同一草稿可对应多条任务以支持多账号
     */
    @Schema(description = "发布目标平台账号ID，同一草稿可对应多条任务以支持多账号")
    private Integer channelAccountId;

    /**
     * 状态，0待发布1发布中2成功3失败4已取消5死信
     */
    @Schema(description = "状态，0待发布1发布中2成功3失败4已取消5死信")
    private Integer status;

    /**
     * 最近一次失败原因，供用户查看
     */
    @Schema(description = "最近一次失败原因，供用户查看")
    private String lastErrorMsg;

    /**
     * 实际发布成功时间
     */
    @Schema(description = "实际发布成功时间")
    private LocalDateTime publishedTime;

    /**
     * 平台返回的帖子ID
     */
    @Schema(description = "平台返回的帖子ID")
    private String platformPostId;

    /**
     * 平台帖子链接
     */
    @Schema(description = "平台帖子链接")
    private String platformPostUrl;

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
