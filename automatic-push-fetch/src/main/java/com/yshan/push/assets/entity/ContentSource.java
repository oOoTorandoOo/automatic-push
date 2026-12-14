package com.yshan.push.assets.entity;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * RSS源表,包括公共源和用户自己订阅的源
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */

@Data
@TableName("tb_content_source")
@Schema(description = "RSS源表,包括公共源和用户自己订阅的源")
@EqualsAndHashCode(callSuper = true)
public class ContentSource extends Model<ContentSource> {
    private static final long serialVersionUID = 1L;

    /**
     * 唯一主键
     */
    @TableId
    @Schema(description = "唯一主键")
    private Integer id;

    /**
     * 内容源名称
     */
    @Schema(description = "内容源名称")
    private String sourceName;

    /**
     * 来源类型，1RSS 2官方API,3爬虫
     */
    @Schema(description = "来源类型，1RSS,2官方API,3爬虫")
    private Integer sourceType;

    /**
     * 第三方提供者, X, 黑客新闻、medium等等
     */
    @Schema(description = "第三方提供者, 如：X, 黑客新闻、medium等等")
    private String provider;
    /**
     * 源语种
     */
    @Schema(description = "源语种")
    private String language;
    /**
     * 第三方提供者配置,JSON格式
     */
    @Schema(description = "第三方提供者令牌配置,JSON格式")
    private String sourceConfig;
    /**
     * 源地址
     */
    @Schema(description = "源地址")
    private String sourceUrl;

    /**
     * 是否需要外网代理
     */
    @Schema(description = "是否需要外网代理")
    private Integer isProxy;
    /**
     * 是否需要翻译
     */
    @Schema(description = "是否需要翻译")
    private Integer isTranslate;


    /**
     * 是否为系统公开的源
     */
    @Schema(description = "是否为系统公开的源")
    private Integer isSystem;

    /**
     * 采集间隔（分钟）
     */
    @Schema(description = "采集间隔（分钟）")
    private Integer fetchIntervalMin;

    /**
     * 增量游标，如ETag或Last-Modified
     */
    @Schema(description = "增量游标，如ETag或Last-Modified")
    private String fetchCursor;

    /**
     * 最近一次采集时间
     */
    @Schema(description = "最近一次采集时间")
    private LocalDateTime lastFetchTime;

    /**
     * 最近采集结果，0未采集1成功2失败
     */
    @Schema(description = "最近采集结果，0未采集1成功2失败")
    private Integer lastFetchStatus;

    /**
     * 最近一次失败原因
     */
    @Schema(description = "最近一次失败原因")
    private String lastErrorMsg;
    /**
     * 资源标签
     */
    @Schema(description = "资源标签")
    private String tags;

    /**
     * 是否公开，默认0不公开，1公开
     */
    @Schema(description = "是否公开，默认0不公开，1公开")
    private Integer isOpen;

    /**
     * 状态，默认1启用 0停用
     */
    @Schema(description = "状态，默认1启用 0停用")
    private Integer status;

    /**
     * 创建源地址的租户ID
     */
    @Schema(description = "创建源地址的租户ID")
    private Integer tenantId;
    /**
     * 排序，倒叙排列
     */
    @Schema(description = "排序")
    private Integer sortOrder;

    /**
     * 创建人用户ID
     */
    @Schema(description = "创建人用户ID")
    private Integer createdBy;
    /**
     * 描述
     */
    @Schema(description = "描述")
    private String description;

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

    /**
     * 渠道账号凭据，不落库。X 官方源拉取前由调用方写入。
     * 约定字段：clientId、clientSecret、userId。
     */
    @TableField(exist = false)
    @Schema(description = "渠道账号凭据，非表字段")
    private JSONObject channelAccount;

}
