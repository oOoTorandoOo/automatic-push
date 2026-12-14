package com.yshan.push.service.impl;

import com.yshan.common.core.service.impl.BaseServiceImpl;
import com.yshan.push.entity.UserAiModel;
import com.yshan.push.mapper.UserAiModelMapper;
import com.yshan.push.service.UserAiModelService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 用户与AI模型关系表
 */
@Slf4j
@Service
public class UserAiModelServiceImpl extends BaseServiceImpl<UserAiModelMapper, UserAiModel> implements UserAiModelService {

}
