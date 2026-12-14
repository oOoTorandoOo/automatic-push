/**
 * @项目名称:
 * @文件名称: ${model}Service 版本号：1.0
 * @创建日期: ${ctime}
 * <p>
 * Copyrights © 2021 瑜山网络 All rights reserved.
 * <p>
 * 注意：本内容仅限于瑜山网络科技有限公司技术内部传阅，禁止外泄以及用于其他的商业目的。
 */
package com.yshan.push.assets.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.yshan.common.core.service.impl.BaseServiceImpl;
import com.yshan.push.assets.entity.UserContentSource;
import com.yshan.push.assets.mapper.UserContentSourceMapper;
import com.yshan.push.assets.service.UserContentSourceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.util.List;

/**
 * 租户订阅的RSS源关系表
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */
@Slf4j
@Service
public class UserContentSourceServiceImpl extends BaseServiceImpl<UserContentSourceMapper, UserContentSource> implements UserContentSourceService {

    @Autowired
    private UserContentSourceMapper userContentSourceMapper;

    @Override
    public boolean create(UserContentSource record) {
        return this.save(record);
    }

    @Override
    public boolean update(UserContentSource record) {
        return this.updateById(record);
    }

    @Override
    public int deleteById(Integer id) {
        return userContentSourceMapper.deleteById(id);
    }

    @Override
    public void deleteAll(List<Integer> ids) {
        for (Integer id : ids) {
            deleteById(id);
        }
    }

    @Override
    public UserContentSource getByProperty(String property, Object value) {
        return this.getOne(new LambdaQueryWrapper<UserContentSource>()
                .eq(UserContentSource::getDeleteMark, 0)
        );

    }

    @Override
    public UserContentSource getByTenantIdAndSid(int tenantId, int sourceId) {
        return this.getOne(new LambdaQueryWrapper<UserContentSource>()
                .eq(UserContentSource::getDeleteMark, 0)
                .eq(UserContentSource::getSourceId, sourceId)
                .eq(UserContentSource::getTenantId, tenantId)
        );

    }



}
