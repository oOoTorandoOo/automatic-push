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

import com.yshan.common.core.web.vo.Paging;
import com.yshan.common.core.service.BaseService;
import com.yshan.common.core.web.param.QueryParam;
import com.yshan.push.translate.entity.TranslateUsage;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 翻译额度使用量记录表
 *
 * @author Liuzl
 * @date 2026-12-12 13:49:58
 */
public interface TranslateUsageService extends BaseService<TranslateUsage> {

    boolean create(TranslateUsage record);

    boolean update(TranslateUsage record);

    int deleteById(Long id);

    void deleteAll(List<Long> ids);

    /**
     * 根据属性获取信息
     * @param property 表字段名，如：id，code等
     * @param value 字段值
     * @return
    */
    TranslateUsage getByProperty(String property, Object value);

    /**
     * 当前统计周期，上海时区的 YYYY-MM。新的月份没有旧行，用量从 0 起算。
     *
     * @return 周期键
     */
    String currentPeriodKey();

    /**
     * 读取本月各配置的用量。没有记录的配置不在结果里，调用方按 0 处理。
     *
     * @param periodKey 周期键
     * @param configIds 配置主键
     * @return configId 到用量行
     */
    Map<Integer, TranslateUsage> mapByPeriod(String periodKey, Collection<Integer> configIds);

    /**
     * 原子增加本月用量。
     *
     * @param configId 配置主键
     * @param code 厂商编码
     * @param amount 本次成功请求的字符数或 token 数
     */
    void addUsedAmount(Integer configId, String code, int amount);

    /**
     * 把本月该配置标成厂商额度用尽。
     *
     * @param configId 配置主键
     * @param code 厂商编码
     */
    void markExhausted(Integer configId, String code);

}
