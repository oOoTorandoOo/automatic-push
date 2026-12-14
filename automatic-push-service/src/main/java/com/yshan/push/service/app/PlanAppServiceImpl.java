package com.yshan.push.service.app;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yshan.push.constants.PushBizConstants;
import com.yshan.push.entity.Plan;
import com.yshan.push.service.PlanService;
import com.yshan.push.vo.PlanCatalogVO;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PlanAppServiceImpl implements PlanAppService {

    private final PlanService planService;

    @Override
    public List<PlanCatalogVO> listCatalog() {
        List<Plan> plans = planService.list(new LambdaQueryWrapper<Plan>()
                .eq(Plan::getDeleteMark, PushBizConstants.NOT_DELETED)
                //大于1
                .eq(Plan::getStatus, 1)
                .orderByAsc(Plan::getSortOrder)
                .orderByAsc(Plan::getId));
        List<PlanCatalogVO> result = new ArrayList<PlanCatalogVO>();
        if (plans == null || plans.isEmpty()) {
            return result;
        }
        for (Plan plan : plans) {
            result.add(toVo(plan));
        }
        return result;
    }

    private PlanCatalogVO toVo(Plan plan) {
        PlanCatalogVO vo = new PlanCatalogVO();
        vo.setId(plan.getId());
        vo.setPlanCode(plan.getPlanCode());
        vo.setPlanName(plan.getPlanName());
        vo.setPlanType(plan.getPlanType());
        vo.setPeriodType(plan.getPeriodType());
        vo.setPeriodValue(plan.getPeriodValue());
        vo.setQuotaAccount(plan.getQuotaAccount());
        vo.setQuotaPublishMonth(plan.getQuotaPublishMonth());
        vo.setQuotaAiMonth(plan.getQuotaAiMonth());
        vo.setQuotaSource(plan.getQuotaSource());
        vo.setPriceAmount(plan.getPriceAmount());
        vo.setDiscountPrice(plan.getDiscountPrice());
        vo.setDiscount(plan.getDiscount());
        vo.setIpaCode(plan.getIpaCode());
        vo.setCurrency(plan.getCurrency());
        vo.setSortOrder(plan.getSortOrder());
        vo.setContent(parseContent(plan.getContent()));
        return vo;
    }

    /**
     * 合法 JSON 对象/数组解析后返回，便于前端直接消费约定键；
     * 售价与配额只取表列，不用 JSON 内数字覆盖。
     */
    private Object parseContent(String raw) {
        if (StringUtils.isBlank(raw)) {
            return "";
        }
        String text = raw.trim();
        if (text.startsWith("{") || text.startsWith("[")) {
            try {
                return JSON.parse(text);
            } catch (Exception e) {
                return raw;
            }
        }
        return raw;
    }
}
