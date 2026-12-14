package com.yshan.push.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * App 只读套餐目录。
 * ipaCode 给 iOS 内购下单使用，discountPrice 是实付价；没有优惠价时前端回退到 priceAmount。
 */
@Data
@Schema(description = "App 只读套餐目录项")
public class PlanCatalogVO {

    private Integer id;
    private String planCode;
    private String planName;
    @Schema(description = "套餐类型，0试用，1创作者，2专业，3工作室")
    private Integer planType;
    @Schema(description = "0天 1月 2年")
    private Integer periodType;
    private Integer periodValue;
    private Integer quotaAccount;
    private Integer quotaPublishMonth;
    private Integer quotaAiMonth;
    private Integer quotaSource;
    @Schema(description = "售价，以列值为准")
    private BigDecimal priceAmount;
    @Schema(description = "优惠价；为空时按 priceAmount 收款")
    private BigDecimal discountPrice;
    private BigDecimal discount;//折扣，1不打折，0.8 表示八折
    @Schema(description = "苹果内购商品 ID")
    private String ipaCode;
    private String currency;
    private Integer sortOrder;
    @Schema(description = "套餐说明：合法 JSON 则返回已解析对象，否则为原字符串")
    private Object content;
}
