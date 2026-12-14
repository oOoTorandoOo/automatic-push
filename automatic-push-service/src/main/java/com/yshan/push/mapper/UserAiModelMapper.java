package com.yshan.push.mapper;

import com.yshan.common.data.datascope.FxBaseMapper;
import com.yshan.push.entity.UserAiModel;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户与AI模型关系表
 */
@Mapper
public interface UserAiModelMapper extends FxBaseMapper<UserAiModel> {

}
