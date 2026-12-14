package com.yshan.push.feign;

import com.yshan.common.core.constant.SecurityConstants;
import com.yshan.common.core.constant.ServiceNameConstants;
import com.yshan.common.core.util.R;
import com.yshan.push.assets.param.ContentAssetsParam;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(contextId = "remoteAssetsService", value = ServiceNameConstants.PUSH_SERVICE)
public interface RemoteAssetsService {

    /**
     * 获取内容素材列表
     * @return R
     */
    @PostMapping("/content/list")
    R getAssetsList(@RequestBody ContentAssetsParam contentAssetsParam, @RequestHeader(SecurityConstants.FROM) String from);

    @GetMapping("/source/list")
    R getSourceList(@RequestParam(value = "sourceIds", required = false) String sourceIds, @RequestHeader(SecurityConstants.FROM) String from);

}