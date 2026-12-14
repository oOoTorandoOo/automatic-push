package com.yshan.push.service.app;

import com.yshan.push.vo.PlanCatalogVO;

import java.util.List;

public interface PlanAppService {

    /**
     * 启用中的套餐目录，按 sort_order 升序。无数据时返回空列表，不编造。
     */
    List<PlanCatalogVO> listCatalog();
}
