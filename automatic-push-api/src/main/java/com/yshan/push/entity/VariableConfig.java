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
 * 变量配置表
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */

@Data
@TableName("tb_variable_config")
@Schema(description = "变量配置表")
@EqualsAndHashCode(callSuper = true)
public class VariableConfig extends Model<VariableConfig> {
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId
    @Schema(description = "主键")
    private Integer id;

    /**
     * 父id
     */
    @Schema(description = "父id")
    private Integer pid;

    /**
     * 变量编码，唯一
     */
    @Schema(description = "变量编码，唯一")
    private String code;

    /**
     * 变量内容
     */
    @Schema(description = "变量内容")
    private String content;

    /**
     * 配置描述
     */
    @Schema(description = "配置描述")
    private String memo;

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
     * 删除标识;删除标识，0未删除1删除
     */
    @Schema(description = "删除标识;删除标识，0未删除1删除")
    private Integer deleteMark;

    
}
