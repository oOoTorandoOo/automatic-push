/**
 * @项目名称:
 * @文件名称: ${model}Service 版本号：1.0
 * @创建日期: ${ctime}
 * <p>
 * Copyrights © 2021 瑜山网络 All rights reserved.
 * <p>
 * 注意：本内容仅限于瑜山网络科技有限公司技术内部传阅，禁止外泄以及用于其他的商业目的。
 */
package com.yshan.push.assets.service;

import com.yshan.common.core.service.BaseService;
import com.yshan.push.assets.entity.ContentAuthor;

import java.util.List;

/**
 * x平台用户表
 *
 * @author Liuzl
 * @date 2026-12-07 10:45:52
 */
public interface ContentAuthorService extends BaseService<ContentAuthor> {

    boolean create(ContentAuthor record);

    boolean update(ContentAuthor record);

    int deleteById(Long id);

    void deleteAll(List<Long> ids);

    /**
     * 根据属性获取信息
     * @param property 表字段名，如：id，code等
     * @param value 字段值
     * @return
    */
    ContentAuthor getByProperty(String property, Object value);

    ContentAuthor findByAuthor(String username, String platform);



}
