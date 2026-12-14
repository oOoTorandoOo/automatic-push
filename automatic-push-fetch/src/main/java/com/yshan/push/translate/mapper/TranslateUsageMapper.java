package com.yshan.push.translate.mapper;

import com.yshan.common.data.datascope.FxBaseMapper;
import com.yshan.push.translate.entity.TranslateUsage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 翻译额度使用量记录表
 *
 * @author Liuzl
 * @date 2026-12-12 13:49:58
 */
@Mapper
public interface TranslateUsageMapper extends FxBaseMapper<TranslateUsage> {

    /**
     * 原子累加本月用量。没有行则插入，已有行则在 used_amount 上相加。
     *
     * @param configId 配置主键
     * @param code 厂商编码
     * @param periodKey 周期键
     * @param amount 本次增量
     * @return 影响行数
     */
//    int addUsedAmount(@Param("configId") Integer configId, @Param("code") String code,
//                      @Param("periodKey") String periodKey, @Param("amount") int amount);
//
//    /**
//     * 把本月该配置标成厂商额度用尽。不改已有的 used_amount。
//     *
//     * @param configId 配置主键
//     * @param code 厂商编码
//     * @param periodKey 周期键
//     * @return 影响行数
//     */
//    int markExhausted(@Param("configId") Integer configId, @Param("code") String code,
//                      @Param("periodKey") String periodKey);
}
