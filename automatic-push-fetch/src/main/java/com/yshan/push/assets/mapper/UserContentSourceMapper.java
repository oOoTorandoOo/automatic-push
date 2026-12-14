package com.yshan.push.assets.mapper;

import com.yshan.common.data.datascope.FxBaseMapper;
import org.apache.ibatis.annotations.Mapper;
import com.yshan.push.assets.entity.UserContentSource;

/**
 * 租户订阅的RSS源关系表
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */
@Mapper
public interface UserContentSourceMapper extends FxBaseMapper<UserContentSource> {

}
