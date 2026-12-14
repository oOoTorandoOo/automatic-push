package com.yshan.push.params.pay;

import com.yshan.common.core.web.param.QueryParam;
import lombok.Data;

@Data
public class PayOrderParam extends QueryParam {
    private String orderNo;
    private Integer category;
    private Long userId;
}
