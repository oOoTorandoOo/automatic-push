package com.yshan.push.service;

import com.yshan.common.core.service.BaseService;
import com.yshan.push.entity.ChannelPlatform;
import com.yshan.push.vo.PublishPlatformCatalogVO;

import java.util.List;

/**
 * 平台支持的发布平台枚举表
 */
public interface ChannelPlatformService extends BaseService<ChannelPlatform> {

    List<ChannelPlatform> getAll();

    ChannelPlatform requirePlatform(String code);

    /**
     * 渠道可用：未删除且 status=0（启用）。编码先 trim，与表内 platform_code 按小写对齐后取表内原值。
     * 表中没有抛出「未支持的渠道」，已停用抛出「渠道已停用」。
     */
    ChannelPlatform requireAvailable(String code);

    List<PublishPlatformCatalogVO> listPlatforms();

}
