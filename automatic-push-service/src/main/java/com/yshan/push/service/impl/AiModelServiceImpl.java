package com.yshan.push.service.impl;

import com.yshan.common.core.service.impl.BaseServiceImpl;
import com.yshan.push.entity.AiModel;
import com.yshan.push.mapper.AiModelMapper;
import com.yshan.push.service.AiModelService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 平台支持的AI模型枚举表
 */
@Slf4j
@Service
public class AiModelServiceImpl extends BaseServiceImpl<AiModelMapper, AiModel> implements AiModelService {

}
