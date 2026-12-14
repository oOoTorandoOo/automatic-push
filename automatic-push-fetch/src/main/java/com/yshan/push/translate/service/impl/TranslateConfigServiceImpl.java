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

import com.yshan.common.core.service.impl.BaseServiceImpl;
import com.yshan.push.translate.entity.TranslateConfig;
import com.yshan.push.translate.mapper.TranslateConfigMapper;
import com.yshan.push.translate.service.TranslateConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.util.List;

/**
 * 翻译配置表
 *
 * @author Liuzl
 * @date 2026-11-30 21:25:23
 */
@Slf4j
@Service
public class TranslateConfigServiceImpl extends BaseServiceImpl<TranslateConfigMapper, TranslateConfig> implements TranslateConfigService {

    @Autowired
    private TranslateConfigMapper translateConfigMapper;

    @Override
    public boolean create(TranslateConfig record) {
        return this.save(record);
    }

    @Override
    public boolean update(TranslateConfig record) {
        return this.updateById(record);
    }

    @Override
    public int deleteById(Long id) {
        return translateConfigMapper.delete(new LambdaQueryWrapper<TranslateConfig>()
                .eq(TranslateConfig::getDeleteMark, 1));
    }

    @Override
    public void deleteAll(List<Long> ids) {
        for (Long id : ids) {
            deleteById(id);
        }
    }

    @Override
    public TranslateConfig getByProperty(String property, Object value) {
        return this.getOne(new LambdaQueryWrapper<TranslateConfig>()
                .eq(TranslateConfig::getDeleteMark, 0)
        );

    }

    @Override
    public List<TranslateConfig> getAll() {
        return this.list(new LambdaQueryWrapper<TranslateConfig>()
                .eq(TranslateConfig::getDeleteMark, 0)
                .eq(TranslateConfig::getStatus, 1)
                .orderByDesc(TranslateConfig::getSortOrder)
        );

    }

    @Override
    public TranslateConfig getByCode(String code) {
        return this.getOne(new LambdaQueryWrapper<TranslateConfig>()
                .eq(TranslateConfig::getDeleteMark, 0)
//                .eq(TranslateConfig::getStatus, 1)
                .eq(TranslateConfig::getCode, code)
        );
    }
    @Override
    public TranslateConfig getMaster() {
        return this.getOne(new LambdaQueryWrapper<TranslateConfig>()
                .eq(TranslateConfig::getDeleteMark, 0)
                .eq(TranslateConfig::getStatus, 1)
                .orderByDesc(TranslateConfig::getSortOrder)
                .last("limit 1")
        );
    }


}
