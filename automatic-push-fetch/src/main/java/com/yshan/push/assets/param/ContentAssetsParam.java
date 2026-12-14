package com.yshan.push.assets.param;

import com.yshan.common.core.web.param.QueryParam;
import lombok.Data;

import java.util.List;

@Data
public class ContentAssetsParam extends QueryParam {

    private String sourceId;
    private Integer tenantId;
    private String authorId;
    private String tags;
    private List<Integer> sourceIds;

}
