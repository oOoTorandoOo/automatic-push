package com.yshan.push.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "我的页资料、会员与配额")
public class MineProfileVO {

    private Long userId;
    private Integer tenantId;
    private String username;
    private String nickname;
    private String avatar;
    private String mobile;
    @Schema(description = "会员类型，0非会员 1标准 2专业")
    private Integer memberType;
    private LocalDateTime memberExpireTime;
    @Schema(description = "积分只展示，不提供兑换")
    private BigDecimal points;
    private String timezone;
    private String locale;
    private MineSubscriptionVO subscription;
    private MineQuotaVO quota;
}
