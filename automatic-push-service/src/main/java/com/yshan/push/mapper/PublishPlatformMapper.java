package com.yshan.push.mapper;

import com.yshan.common.data.datascope.FxBaseMapper;
import org.apache.ibatis.annotations.Mapper;
import com.yshan.push.entity.PublishPlatform;

/**
 * 任务发布的平台表，一对多
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */
@Mapper
public interface PublishPlatformMapper extends FxBaseMapper<PublishPlatform> {

}
