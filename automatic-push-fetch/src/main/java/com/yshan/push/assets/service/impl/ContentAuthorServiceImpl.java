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
import com.yshan.push.assets.entity.ContentAuthor;
import com.yshan.push.assets.mapper.ContentAuthorMapper;
import com.yshan.push.assets.service.ContentAuthorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.util.List;

/**
 * x平台用户表
 *
 * @author Liuzl
 * @date 2026-12-07 10:45:52
 */
@Slf4j
@Service
public class ContentAuthorServiceImpl extends BaseServiceImpl<ContentAuthorMapper, ContentAuthor> implements ContentAuthorService {

    @Autowired
    private ContentAuthorMapper contentAuthorMapper;

    @Override
    public boolean create(ContentAuthor record) {
        return this.save(record);
    }

    @Override
    public boolean update(ContentAuthor record) {
        return this.updateById(record);
    }

    @Override
    public int deleteById(Long id) {
        return contentAuthorMapper.delete(new LambdaQueryWrapper<ContentAuthor>()
                .eq(ContentAuthor::getDeleteMark, 1));
    }

    @Override
    public void deleteAll(List<Long> ids) {
        for (Long id : ids) {
            deleteById(id);
        }
    }

    @Override
    public ContentAuthor getByProperty(String property, Object value) {
        return this.getOne(new LambdaQueryWrapper<ContentAuthor>()
                .eq(ContentAuthor::getDeleteMark, 0)
        );
    }

    @Override
    public ContentAuthor findByAuthor(String username, String platform) {
        return this.getOne(new LambdaQueryWrapper<ContentAuthor>()
                .eq(ContentAuthor::getPlateformType, platform)
                .eq(ContentAuthor::getUsername, username)
                .eq(ContentAuthor::getDeleteMark, 0)
        );
    }


}
