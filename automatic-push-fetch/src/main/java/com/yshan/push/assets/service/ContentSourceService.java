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
import com.yshan.push.assets.entity.ContentSource;
import com.yshan.push.assets.vo.ContentSourceVO;

import java.util.List;
import java.util.Set;

/**
 * 内容源表
 *
 * @author Liuzl
 * @date 2026-11-23 16:46:50
 */
public interface ContentSourceService extends BaseService<ContentSource> {

    boolean create(ContentSource record);

    boolean update(ContentSource record);

    int deleteById(Long id);

    void deleteAll(List<Long> ids);

    /**
     * 根据属性获取信息
     * @param property 表字段名，如：id，code等
     * @param value 字段值
     * @return
    */
    ContentSource getByProperty(String property, Object value);

    List<ContentSourceVO> getSources(List<Integer> sourceIds);

    List<ContentSourceVO> listSources();

    Set<Integer> visibleSourceIds(Integer tenantId, Integer sourceIdFilter);


}
