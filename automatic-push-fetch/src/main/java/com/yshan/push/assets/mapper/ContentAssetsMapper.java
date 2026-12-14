package com.yshan.push.assets.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.common.data.datascope.FxBaseMapper;
import com.yshan.push.assets.entity.ContentAssets;
import com.yshan.push.assets.param.ContentAssetsParam;
import com.yshan.push.assets.vo.ContentAssetVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 文章素材表
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */
@Mapper
public interface ContentAssetsMapper extends FxBaseMapper<ContentAssets> {

    IPage<ContentAssetVO> selectContentAssets(@Param("page") Page page, @Param("param") ContentAssetsParam param);


}
