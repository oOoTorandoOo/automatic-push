package com.yshan.push.params;

import lombok.Data;

@Data
public class SubscriptionPriceParam implements java.io.Serializable {
    private String planCode; // 套餐id
    private Integer planType; // 套餐类型， 1-标准版，2-专业版 或者 基础款，全品种等
    private String period; // 套餐周期，monthly-月度，quarterly-季度，yearly-年度
    private Boolean isNewUser; // 是否新用户专享
    private Long userId; // 用户ID

}
