/**
 * @项目名称:
 * @文件名称: ${model}Service 版本号：1.0
 * @创建日期: ${ctime}
 * <p>
 * Copyrights © 2021 瑜山网络 All rights reserved.
 * <p>
 * 注意：本内容仅限于瑜山网络科技有限公司技术内部传阅，禁止外泄以及用于其他的商业目的。
 */
package com.yshan.push.service;

import com.yshan.common.core.web.vo.Paging;
import com.yshan.common.core.service.BaseService;
import com.yshan.common.core.web.param.QueryParam;
import com.yshan.push.entity.Plan;

import java.util.List;

/**
 * 套餐表
 *
 * @author Liuzl
 * @date 2026-11-23 16:46:50
 */
public interface PlanService extends BaseService<Plan> {

    boolean create(Plan record);

    boolean update(Plan record);

    int deleteById(Long id);

    void deleteAll(List<Long> ids);

    /**
     * 根据属性获取信息
     * @param property 表字段名，如：id，code等
     * @param value 字段值
     * @return
    */
    Plan getByProperty(String property, Object value);
    Plan getByPlanCode(String planCode);

    Plan getByIpaCode(String ipaCode);



}
