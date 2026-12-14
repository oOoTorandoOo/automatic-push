package com.yshan.push.translate.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.v3.oas.annotations.media.Schema;
import com.yshan.common.core.util.TenantTable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 翻译额度使用量记录表
 *
 * @author Liuzl
 * @date 2026-12-12 13:49:58
 */

@Data
@TableName("tb_translate_usage")
@Schema(description = "翻译额度使用量记录表")
@EqualsAndHashCode(callSuper = true)
public class TranslateUsage extends Model<TranslateUsage> {
    private static final long serialVersionUID = 1L;

    /**
     * 唯一主键
     */
    @TableId
    @Schema(description = "唯一主键")
    private Integer id;

    /**
     * 翻译配置表 ID
     */
    @Schema(description = "翻译配置表 ID")
    private Integer configId;

    /**
     * 翻译提供商对应的编码
     */
    @Schema(description = "翻译提供商对应的编码")
    private String code;

    /**
     * 统计周期，格式：2026-12
     */
    @Schema(description = "统计周期，格式：2026-12")
    private String periodKey;

    /**
     * 当前使用量
     */
    @Schema(description = "当前使用量")
    private Integer usedAmount;

    /**
     * 是否用完免费额度，0 未用完，1 用完
     */
    @Schema(description = "是否用完免费额度，0 未用完，1 用完")
    private Integer exhausted;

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
