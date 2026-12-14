package com.yshan.push.mapper;

import com.yshan.common.data.datascope.FxBaseMapper;
import com.yshan.push.entity.AiModel;
import org.apache.ibatis.annotations.Mapper;

/**
 * 平台支持的AI模型枚举表
 */
@Mapper
public interface AiModelMapper extends FxBaseMapper<AiModel> {

}
