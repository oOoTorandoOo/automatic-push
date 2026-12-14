package com.yshan.push.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "本月配额，只读")
public class MineQuotaVO {

    private String periodKey;
    private Integer publishUsed;
    private Integer publishLimit;
    private Integer aiUsed;
    private Integer aiLimit;
    private Integer accountUsed;
    private Integer accountLimit;
    private Integer sourceUsed;
    private Integer sourceLimit;
}
