package com.yshan.push.controller.api;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.common.core.util.R;
import com.yshan.push.assets.entity.ContentAssets;
import com.yshan.push.assets.param.ContentAssetsParam;
import com.yshan.push.assets.service.ContentAssetsService;
import com.yshan.push.assets.service.ContentSourceService;
import com.yshan.push.service.app.IngestAppService;
import com.yshan.push.assets.vo.ContentAssetVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.*;

/**
 * 选品：待选池列表、详情、选入作品池、按租户丢弃。
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/assets")
@Tag(description = "assets", name = "素材管理")
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class AssetsController {

    private final IngestAppService ingestAppService;
    private final ContentAssetsService contentAssetsService;
    private final ContentSourceService contentSourceService;

//    @Inner(value = false)
    @Operation(summary = "选品列表，支持按源过滤、分页")
    @GetMapping("/list")
    public R page(ContentAssetsParam assetsParam) {
        try {
//            return R.ok(ingestAppService.pageAssets(page, sourceId));
            return R.ok(contentAssetsService.getListByParam(assetsParam));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return R.failed(e.getMessage());
        }
    }

    @Operation(summary = "素材详情")
    @GetMapping("/{assetsId}")
    public R detail(@PathVariable Integer assetsId) {
        try {
            return R.ok(ingestAppService.detail(assetsId));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return R.failed(e.getMessage());
        }
    }

    @Operation(summary = "选择素材进入作品池，已选择则不可重复")
    @PostMapping("/{assetsId}/select")
    public R select(@PathVariable Integer assetsId) {
        try {
            return R.ok(ingestAppService.select(assetsId));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return R.failed(e.getMessage());
        }
    }

    @Operation(summary = "丢弃素材，只影响当前租户")
    @PostMapping("/{assetsId}/discard")
    public R discard(@PathVariable Integer assetsId) {
        try {
            ingestAppService.discard(assetsId);
            return R.ok();
        } catch (IllegalArgumentException | IllegalStateException e) {
            return R.failed(e.getMessage());
        }
    }

    @Operation(summary = "素材逻辑删除")
    @PostMapping("/{assetsId}/delete")
    public R delete(@PathVariable Integer assetsId) {
        try {
            return R.ok(contentAssetsService.deleteById(assetsId));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return R.failed(e.getMessage());
        }
    }

    @Operation(summary = "素材更新")
    @PostMapping("/update")
    public R updateById(@RequestBody ContentAssetVO ingestAssetVO) {
        if(ingestAssetVO.getAssetsId() == null) {
            return R.failed("素材ID不能为空");
        }
        ContentAssets contentAssets = contentAssetsService.getById(ingestAssetVO.getAssetsId());
        if(contentAssets == null) {
            return R.failed("素材不存在");
        }
        BeanUtils.copyProperties(ingestAssetVO, contentAssets);
        String summary = ingestAssetVO.getSummary();
        if(StringUtils.isBlank(summary)) {
            summary = contentAssets.getContent().length() > 100 ? contentAssets.getContent().substring(0, 100) : contentAssets.getContent();
        }
        contentAssets.setSummary(summary);
        return R.ok(contentAssetsService.updateById(contentAssets));
    }


}
