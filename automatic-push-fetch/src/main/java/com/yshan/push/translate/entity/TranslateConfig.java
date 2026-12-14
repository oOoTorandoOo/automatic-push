package com.yshan.push.translate.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 翻译配置表
 *
 * @author Liuzl
 * @date 2026-11-30 21:25:23
 */

@Data
@TableName("tb_translate_config")
@Schema(description = "翻译配置表")
@EqualsAndHashCode(callSuper = true)
public class TranslateConfig extends Model<TranslateConfig> {
    private static final long serialVersionUID = 1L;

    /**
     * 唯一主键
     */
    @TableId
    @Schema(description = "唯一主键")
    private Integer id;

    /**
     * 编码
     */
    @Schema(description = "编码")
    private String code;

    /**
     * 名称
     */
    @Schema(description = "名称")
    private String name;

    /**
     * 翻译类型，1常规翻译，2AI翻译
     */
    @Schema(description = "翻译类型，1常规翻译，2AI翻译")
    private Integer type;

    /**
     * 使用的ai模型
     */
    @Schema(description = "使用的ai模型")
    private String aiModel;

    /**
     * 第三方的apiKey
     */
    @Schema(description = "第三方的apiKey")
    private String apiKey;

    /**
     * 请求地址
     */
    @Schema(description = "请求地址")
    private String requestUrl;

    /**
     * 排序，值大靠前
     */
    @Schema(description = "排序，值大靠前")
    private Integer sortOrder;

    /**
     * 状态，1启用0停用
     */
    @Schema(description = "状态，1启用0停用")
    private Integer status;

    /**
     * 是否启动代理，默认0不启用，1启用
     */
    @Schema(description = "是否启动代理，默认0不启用，1启用")
    private Integer isProxy;

    /**
     * 是否参与免费轮换
     * is_free = 1 表示参加免费轮换；
     * is_free = 0 表示只在全部免费额度用完后，作为收费通道。
     */
    @Schema(description = "是否有免费额度")
    private Integer isFree;

    /**
     * 免费额度
     */
    @Schema(description = "免费额度")
    private Integer freeQuota;
    /**
     * 免费用完后，是否还允许这家按收费继续用。1 可以，0 本月停用这家
     */
    @Schema(description = "是否还允许这家按收费继续用")
    private Integer billAfterFree;
    /**
     * 额度单位
     */
    @Schema(description = "额度单位")
    private String quotaUnit;

    /**
     * 第三方客户端ID
     */
    @Schema(description = "第三方客户端ID")
    private String clientId;

    /**
     * 第三方客户端密钥
     */
    @Schema(description = "第三方客户端密钥")
    private String clientSecret;

    /**
     * 备注
     */
    @Schema(description = "备注")
    private String remark;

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
