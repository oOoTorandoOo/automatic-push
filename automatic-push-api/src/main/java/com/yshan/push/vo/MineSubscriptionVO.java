package com.yshan.push.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "当前订阅")
public class MineSubscriptionVO {

    private Integer subscriptionId;
    private Integer planId;
    private String planCode;
    private String planName;
    @Schema(description = "0试用中 1已生效 2已过期 3已取消 4已暂停")
    private Integer status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer autoRenew;
    private Integer planType;
}
