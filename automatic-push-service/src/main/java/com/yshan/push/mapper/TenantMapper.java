package com.yshan.push.mapper;

import com.yshan.common.data.datascope.FxBaseMapper;
import org.apache.ibatis.annotations.Mapper;
import com.yshan.push.entity.Tenant;

/**
 * 租户表
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */
@Mapper
public interface TenantMapper extends FxBaseMapper<Tenant> {

}
