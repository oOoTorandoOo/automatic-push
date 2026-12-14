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
import com.yshan.push.assets.entity.UserContentSource;

import java.util.List;

/**
 * 租户订阅的RSS源关系表
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */
public interface UserContentSourceService extends BaseService<UserContentSource> {

    boolean create(UserContentSource record);

    boolean update(UserContentSource record);

    int deleteById(Integer id);

    void deleteAll(List<Integer> ids);

    /**
     * 根据属性获取信息
     * @param property 表字段名，如：id，code等
     * @param value 字段值
     * @return
    */
    UserContentSource getByProperty(String property, Object value);

    UserContentSource getByTenantIdAndSid(int tenantId, int sourceId);

}
