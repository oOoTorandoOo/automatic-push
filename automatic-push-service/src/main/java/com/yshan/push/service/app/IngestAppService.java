package com.yshan.push.service.app;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.push.vo.DraftVO;
import com.yshan.push.assets.vo.ContentAssetVO;

public interface IngestAppService {

    IPage<ContentAssetVO> pageAssets(Page page, Integer sourceId);

    ContentAssetVO detail(Integer assetsId);

    DraftVO select(Integer assetsId);

    void discard(Integer assetsId);
}
