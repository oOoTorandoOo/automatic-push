/**
 * @项目名称:
 * @文件名称: ${model}Service 版本号：1.0
 * @创建日期: ${ctime}
 * <p>
 * Copyrights © 2021 瑜山网络 All rights reserved.
 * <p>
 * 注意：本内容仅限于瑜山网络科技有限公司技术内部传阅，禁止外泄以及用于其他的商业目的。
 */
package com.yshan.push.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yshan.common.core.service.impl.BaseServiceImpl;
import com.yshan.push.constants.RedisConstants;
import com.yshan.push.entity.VariableConfig;
import com.yshan.push.mapper.VariableConfigMapper;
import com.yshan.push.service.RedisService;
import com.yshan.push.service.VariableConfigService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.List;

/**
 * 变量配置表
 *
 * @author Liuzl
 * @date 2025-10-31 22:34:36
 */
@Slf4j
@Service
public class VariableConfigServiceImpl extends BaseServiceImpl<VariableConfigMapper, VariableConfig> implements VariableConfigService {

    @Autowired
    private VariableConfigMapper variableConfigMapper;
    @Autowired
    private RedisService redisService;

    @Override
    public boolean create(VariableConfig record) {
        return this.save(record);
    }

    @Override
    public boolean update(VariableConfig record) {
        return this.updateById(record);
    }

    @Override
    public int deleteById(Long id) {
        return variableConfigMapper.delete(new LambdaQueryWrapper<VariableConfig>()
                .eq(VariableConfig::getDeleteMark, 1));
    }

    @Override
    public void deleteAll(List<Long> ids) {
        for (Long id : ids) {
            deleteById(id);
        }
    }

    @Override
    public VariableConfig getByProperty(String property, Object value) {
        return this.getOne(new LambdaQueryWrapper<VariableConfig>()
                .eq(VariableConfig::getDeleteMark, 0)
        );

    }

    public VariableConfig getByVariableCode(String code) {
        return this.getOne(new LambdaQueryWrapper<VariableConfig>()
                .eq(VariableConfig::getDeleteMark, 0)
                .eq(VariableConfig::getCode, code)
        );

    }

    public List<VariableConfig> getAll() {
        LambdaQueryWrapper<VariableConfig> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(VariableConfig::getCode, VariableConfig::getContent);
        queryWrapper.eq(VariableConfig::getDeleteMark, 0);
        return this.list(queryWrapper);
    }

    /**
     * 项目启动，加载配置到redis缓存中
     */
    @PostConstruct
    public void init() {
        List<VariableConfig> configs = getAll();
        String redisKey = RedisConstants.PUSH_VARIABLE_CONFIG;
        for (VariableConfig config : configs) {
            redisService.hSet(redisKey, config.getCode(), config.getContent());
        }
    }

    @Override
    public String getByCode(String code) {
        String redisKey = RedisConstants.PUSH_VARIABLE_CONFIG;
        String content = (String)redisService.hGet(redisKey, code);
        if(StringUtils.isBlank(content)) {
            VariableConfig variableConfig = getByVariableCode(code);
            if(variableConfig != null) {
                content = variableConfig.getContent();
                redisService.hSet(redisKey, code, content);
            }
        }
        return content;
    }

    @Override
    public void refreshCache() {
        String redisKey = RedisConstants.PUSH_VARIABLE_CONFIG;
        redisService.delete(redisKey);
        init();
    }



}
