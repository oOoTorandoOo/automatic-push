package com.yshan.push.controller.admin;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.common.core.util.R;
import com.yshan.common.log.annotation.SysLog;
import com.yshan.push.assets.entity.ContentAssets;
import com.yshan.push.assets.service.ContentAssetsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpHeaders;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 文章素材表
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */
@Slf4j
@RestController
@RequestMapping("/contentassets" )
@Tag(description = "contentassets" , name = "文章素材表管理" )
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class ContentAssetsController {

    private final ContentAssetsService contentAssetsService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param contentAssets 文章素材表
     * @return
     */
    @Operation(summary = "分页查询", description = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('push_contentassets_view')" )
    public R getContentAssetsPage(Page page, ContentAssets contentAssets) {
        return R.ok(contentAssetsService.page(page, Wrappers.query(contentAssets)));
    }


    /**
     * 通过id查询文章素材表
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id查询", description = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_contentassets_view')" )
    public R getById(@PathVariable("id" ) Integer id) {
        return R.ok(contentAssetsService.getById(id));
    }

    /**
     * 新增文章素材表
     * @param contentAssets 文章素材表
     * @return R
     */
    @Operation(summary = "新增文章素材表", description = "新增文章素材表")
    @SysLog("新增文章素材表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('push_contentassets_add')" )
    public R save(@RequestBody ContentAssets contentAssets) {
        return R.ok(contentAssetsService.save(contentAssets));
    }

    /**
     * 修改文章素材表
     * @param contentAssets 文章素材表
     * @return R
     */
    @Operation(summary = "修改文章素材表", description = "修改文章素材表")
    @SysLog("修改文章素材表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('push_contentassets_edit')" )
    public R updateById(@RequestBody ContentAssets contentAssets) {
        return R.ok(contentAssetsService.updateById(contentAssets));
    }

    /**
     * 通过id删除文章素材表
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id删除文章素材表", description = "通过id删除文章素材表")
    @SysLog("通过id删除文章素材表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_contentassets_del')" )
    public R removeById(@PathVariable Integer id) {
        return R.ok(contentAssetsService.removeById(id));
    }

}
