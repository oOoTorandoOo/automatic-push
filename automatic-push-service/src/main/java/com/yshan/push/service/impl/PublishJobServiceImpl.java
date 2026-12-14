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
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.yshan.common.core.web.param.QueryParam;
import com.yshan.common.core.web.vo.Paging;
import com.yshan.common.core.service.impl.BaseServiceImpl;
import com.yshan.push.entity.PublishJob;
import com.yshan.push.mapper.PublishJobMapper;
import com.yshan.push.service.PublishJobService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.util.List;

/**
 * 发布任务表
 *
 * @author Liuzl
 * @date 2026-11-23 16:46:50
 */
@Slf4j
@Service
public class PublishJobServiceImpl extends BaseServiceImpl<PublishJobMapper, PublishJob> implements PublishJobService {

    @Autowired
    private PublishJobMapper publishJobMapper;

    @Override
    public boolean create(PublishJob record) {
        return this.save(record);
    }

    @Override
    public boolean update(PublishJob record) {
        return this.updateById(record);
    }

    @Override
    public int deleteById(Long id) {
        return publishJobMapper.delete(new LambdaQueryWrapper<PublishJob>()
                .eq(PublishJob::getDeleteMark, 1));
    }

    @Override
    public void deleteAll(List<Long> ids) {
        for (Long id : ids) {
            deleteById(id);
        }
    }

    @Override
    public PublishJob getByProperty(String property, Object value) {
        return this.getOne(new LambdaQueryWrapper<PublishJob>()
                .eq(PublishJob::getDeleteMark, 0)
        );

    }
    @Override
    public PublishJob getTenantIdAndDraftId(Integer tenantId, Integer draftId) {
        return this.getOne(new LambdaQueryWrapper<PublishJob>()
                .eq(PublishJob::getDeleteMark, 0)
                .eq(PublishJob::getTenantId, tenantId)
                .eq(PublishJob::getDraftId, draftId)
        );

    }



}
