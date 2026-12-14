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
import com.yshan.common.security.service.HxjUser;
import com.yshan.common.security.util.SecurityUtils;
import com.yshan.push.assets.entity.ContentSource;
import com.yshan.push.assets.entity.UserContentSource;
import com.yshan.push.assets.mapper.ContentSourceMapper;
import com.yshan.push.assets.service.ContentSourceService;
import com.yshan.push.assets.service.UserContentSourceService;
import com.yshan.push.assets.vo.ContentSourceVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.util.*;

/**
 * 内容源表
 *
 * @author Liuzl
 * @date 2026-11-23 16:46:50
 */
@Slf4j
@Service
public class ContentSourceServiceImpl extends BaseServiceImpl<ContentSourceMapper, ContentSource> implements ContentSourceService {

    private static final int NOT_DELETED = 0;
    private static final int SOURCE_ENABLED = 1;
    private static final int SOURCE_OPEN = 1;
    private static final int SYSTEM_TENANT_ID = 0;
    private static final int USER_SOURCE_ENABLED = 0;

    @Autowired
    private ContentSourceMapper contentSourceMapper;

    @Autowired
    private UserContentSourceService userContentSourceService;
    @Override
    public boolean create(ContentSource record) {
        return this.save(record);
    }

    @Override
    public boolean update(ContentSource record) {
        return this.updateById(record);
    }

    @Override
    public int deleteById(Long id) {
        return contentSourceMapper.delete(new LambdaQueryWrapper<ContentSource>()
                .eq(ContentSource::getDeleteMark, 1));
    }

    @Override
    public void deleteAll(List<Long> ids) {
        for (Long id : ids) {
            deleteById(id);
        }
    }

    @Override
    public ContentSource getByProperty(String property, Object value) {
        return this.getOne(new LambdaQueryWrapper<ContentSource>()
                .eq(ContentSource::getDeleteMark, 0)
        );

    }

    @Override
    public List<ContentSourceVO> getSources(List<Integer> sourceIds) {
        if (sourceIds.isEmpty()) {
            return Collections.emptyList();
        }
        List<ContentSource> sources = this.list(new LambdaQueryWrapper<ContentSource>()
                .in(ContentSource::getId, sourceIds)
                .eq(ContentSource::getDeleteMark, NOT_DELETED)
                .orderByDesc(ContentSource::getSortOrder)
                .orderByDesc(ContentSource::getId)
        );
        List<ContentSourceVO> result = new ArrayList<ContentSourceVO>();
        for (ContentSource source : sources) {
            ContentSourceVO vo = new ContentSourceVO();
            vo.setSourceId(source.getId());
            vo.setSourceName(source.getSourceName());
            vo.setSourceType(source.getSourceType());
            vo.setSourceUrl(source.getSourceUrl());
//            vo.setSystemSource(Integer.valueOf(SYSTEM_TENANT_ID).equals(source.getTenantId()));
            result.add(vo);
        }
        return result;
    }

    @Override
    public List<ContentSourceVO> listSources() {
        HxjUser user = SecurityUtils.getUser();
        Integer tenantId = null;
        if (user != null && user.getTenantId() != null) {
            tenantId = user.getTenantId().intValue();
        }

        Set<Integer> ids = visibleSourceIds(tenantId, null);
        if (ids.isEmpty()) {
            return Collections.emptyList();
        }
        List<ContentSource> sources = this.list(new LambdaQueryWrapper<ContentSource>()
                .in(ContentSource::getId, ids)
                .eq(ContentSource::getDeleteMark, NOT_DELETED)
                .orderByAsc(ContentSource::getIsSystem)
                .orderByDesc(ContentSource::getSortOrder)
                .orderByDesc(ContentSource::getId)
        );
        List<ContentSourceVO> result = new ArrayList<ContentSourceVO>();
        for (ContentSource source : sources) {
            ContentSourceVO vo = new ContentSourceVO();
            vo.setSourceId(source.getId());
            vo.setSourceName(source.getSourceName());
            vo.setSourceType(source.getSourceType());
            vo.setSourceUrl(source.getSourceUrl());
            vo.setSystemSource(Integer.valueOf(SYSTEM_TENANT_ID).equals(source.getTenantId()));
            result.add(vo);
        }
        return result;
    }

    @Override
    public Set<Integer> visibleSourceIds(Integer tenantId, Integer sourceIdFilter) {

        Set<Integer> ids = new HashSet<Integer>();
        if (sourceIdFilter != null) {
            return Collections.singleton(sourceIdFilter);
        }

        LambdaQueryWrapper wrapper = new LambdaQueryWrapper<ContentSource>()
//                .eq(ContentSource::getIsSystem, SOURCE_OPEN)
                .eq(ContentSource::getIsOpen, SOURCE_OPEN)
                .eq(ContentSource::getStatus, SOURCE_ENABLED)
                .eq(ContentSource::getDeleteMark, NOT_DELETED);

        List<ContentSource> systemSources = this.list(wrapper);
        for (ContentSource source : systemSources) {
            ids.add(source.getId());
        }
        //查询租户下的内容源
        if(tenantId != null) {
            List<ContentSource> tenantSources = this.list(new LambdaQueryWrapper<ContentSource>()
                    .eq(ContentSource::getTenantId, tenantId)
                    .eq(ContentSource::getStatus, SOURCE_ENABLED)
                    .eq(ContentSource::getDeleteMark, NOT_DELETED));
            for (ContentSource source : tenantSources) {
                ids.add(source.getId());
            }

            List<UserContentSource> subscribed = userContentSourceService.list(new LambdaQueryWrapper<UserContentSource>()
                    .eq(UserContentSource::getTenantId, tenantId)
                    .eq(UserContentSource::getStatus, USER_SOURCE_ENABLED)
                    .eq(UserContentSource::getDeleteMark, NOT_DELETED));
            for (UserContentSource item : subscribed) {
                if (item.getSourceId() != null) {
                    ids.add(item.getSourceId());
                }
            }
        }

        return ids;
    }


}
