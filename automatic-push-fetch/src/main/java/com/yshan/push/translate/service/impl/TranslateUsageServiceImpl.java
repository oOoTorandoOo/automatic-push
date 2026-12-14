/**
 * @项目名称:
 * @文件名称: ${model}Service 版本号：1.0
 * @创建日期: ${ctime}
 * <p>
 * Copyrights © 2021 瑜山网络 All rights reserved.
 * <p>
 * 注意：本内容仅限于瑜山网络科技有限公司技术内部传阅，禁止外泄以及用于其他的商业目的。
 */
package com.yshan.push.translate.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.yshan.common.core.web.param.QueryParam;
import com.yshan.common.core.web.vo.Paging;
import com.yshan.common.core.service.impl.BaseServiceImpl;
import com.yshan.push.translate.entity.TranslateUsage;
import com.yshan.push.translate.mapper.TranslateUsageMapper;
import com.yshan.push.translate.service.TranslateUsageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.time.ZoneId;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 翻译额度使用量记录表
 *
 * @author Liuzl
 * @date 2026-12-12 13:49:58
 */
@Slf4j
@Service
public class TranslateUsageServiceImpl extends BaseServiceImpl<TranslateUsageMapper, TranslateUsage>
        implements TranslateUsageService {

    private static final ZoneId SHANGHAI = ZoneId.of("Asia/Shanghai");

    @Autowired
    private TranslateUsageMapper translateUsageMapper;

    @Override
    public boolean create(TranslateUsage record) {
        return this.save(record);
    }

    @Override
    public boolean update(TranslateUsage record) {
        return this.updateById(record);
    }

    @Override
    public int deleteById(Long id) {
        return translateUsageMapper.delete(new LambdaQueryWrapper<TranslateUsage>()
                .eq(TranslateUsage::getDeleteMark, 1));
    }

    @Override
    public void deleteAll(List<Long> ids) {
        for (Long id : ids) {
            deleteById(id);
        }
    }

    @Override
    public TranslateUsage getByProperty(String property, Object value) {
        return this.getOne(new LambdaQueryWrapper<TranslateUsage>()
                .eq(TranslateUsage::getDeleteMark, 0));

    }

    @Override
    public String currentPeriodKey() {
        return YearMonth.now(SHANGHAI).toString();
    }

    @Override
    public Map<Integer, TranslateUsage> mapByPeriod(String periodKey, Collection<Integer> configIds) {
        Map<Integer, TranslateUsage> result = new HashMap<Integer, TranslateUsage>();
        if (periodKey == null || configIds == null || configIds.isEmpty()) {
            return result;
        }
        List<TranslateUsage> rows = this.list(new LambdaQueryWrapper<TranslateUsage>()
                .eq(TranslateUsage::getDeleteMark, 0)
                .eq(TranslateUsage::getPeriodKey, periodKey)
                .in(TranslateUsage::getConfigId, configIds));
        if (rows == null) {
            return result;
        }
        for (TranslateUsage row : rows) {
            result.put(row.getConfigId(), row);
        }
        return result;
    }

    @Override
    public void addUsedAmount(Integer configId, String code, int amount) {
        if (configId == null || amount <= 0) {
            return;
        }

        TranslateUsage usage = getByConfigIdAndPeriodKey(configId, currentPeriodKey());
        if (usage == null) {
            usage = new TranslateUsage();
            usage.setConfigId(configId);
            usage.setCode(code);
            usage.setPeriodKey(currentPeriodKey());
            usage.setUsedAmount(amount);
            usage.setExhausted(0);
            this.save(usage);
        } else {
            usage.setUsedAmount(usage.getUsedAmount() + amount);
            this.updateById(usage);
        }
    }

    @Override
    public void markExhausted(Integer configId, String code) {
        if (configId == null) {
            return;
        }
        TranslateUsage usage = getByConfigIdAndPeriodKey(configId, currentPeriodKey());
        if (usage == null) {
            return;
        }
        usage.setExhausted(1);
        this.updateById(usage);
    }

    // @Override
    public TranslateUsage getByConfigIdAndPeriodKey(Integer configId, String periodKey) {
        return this.getOne(new LambdaQueryWrapper<TranslateUsage>()
                .eq(TranslateUsage::getDeleteMark, 0)
                .eq(TranslateUsage::getConfigId, configId)
                .eq(TranslateUsage::getPeriodKey, periodKey));
    }

}
