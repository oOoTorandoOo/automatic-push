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
 * 
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */

@Data
@TableName("fx_sequence")
@Schema(description = "")
@EqualsAndHashCode(callSuper = true)
public class FxSequence extends Model<FxSequence> {
    private static final long serialVersionUID = 1L;

    /**
     * 
     */
    @TableId
    @Schema(description = "")
    private Long id;

    /**
     * 
     */
    @Schema(description = "")
    private Long value;

    /**
     * 
     */
    @Schema(description = "")
    private String name;

    /**
     * 
     */
    @Schema(description = "")
    private LocalDateTime gmtCreate;

    /**
     * 
     */
    @Schema(description = "")
    private LocalDateTime gmtModified;

    
}
