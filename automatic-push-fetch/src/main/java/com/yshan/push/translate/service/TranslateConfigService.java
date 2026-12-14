/**
 * @项目名称:
 * @文件名称: ${model}Service 版本号：1.0
 * @创建日期: ${ctime}
 * <p>
 * Copyrights © 2021 瑜山网络 All rights reserved.
 * <p>
 * 注意：本内容仅限于瑜山网络科技有限公司技术内部传阅，禁止外泄以及用于其他的商业目的。
 */
package com.yshan.push.translate.service;

import com.yshan.common.core.service.BaseService;
import com.yshan.push.translate.entity.TranslateConfig;

import java.util.List;

/**
 * 翻译配置表
 *
 * @author Liuzl
 * @date 2026-11-30 21:25:23
 */
public interface TranslateConfigService extends BaseService<TranslateConfig> {

    boolean create(TranslateConfig record);

    boolean update(TranslateConfig record);

    int deleteById(Long id);

    void deleteAll(List<Long> ids);

    /**
     * 根据属性获取信息
     * @param property 表字段名，如：id，code等
     * @param value 字段值
     * @return
    */
    TranslateConfig getByProperty(String property, Object value);

    List<TranslateConfig> getAll();

    TranslateConfig getByCode(String code);

    /**
     * 翻译厂商默认使用排序排在最前面的一家
     * @return
     */
    TranslateConfig getMaster();

}
