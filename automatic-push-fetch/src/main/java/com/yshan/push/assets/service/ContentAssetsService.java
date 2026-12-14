package com.yshan.push.assets.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.common.core.service.BaseService;
import com.yshan.push.assets.entity.ContentAssets;
import com.yshan.push.assets.fetch.rss.ContentFetchResult;
import com.yshan.push.assets.param.ContentAssetsParam;
import com.yshan.push.assets.vo.ContentAssetVO;

import java.util.List;

/**
 * 按内容源把 RSS 文章写入待选内容池。
 */
public interface ContentAssetsService extends BaseService<ContentAssets> {

    boolean create(ContentAssets record);

    boolean update(ContentAssets record);

    int deleteById(Integer id);

    void deleteAll(List<Integer> ids);

//    List<ContentAssets> getListByParam(ContentAssetsParam contentAssetsParam);

    /**
     * 拉取已到采集间隔的启用 RSS 源。
     */
    ContentFetchResult fetchDueSources();

    /**
     * 立刻拉取指定内容源，不受采集间隔限制。源必须启用且未删除。
     *
     * @param sourceId 内容源 ID
     */
    ContentFetchResult fetchSource(Integer sourceId);

    IPage<ContentAssetVO> getListByParam(ContentAssetsParam param);
    IPage<ContentAssetVO> pageAssets(Page page, Integer sourceId);

}
