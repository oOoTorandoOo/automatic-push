package com.yshan.push.controller.admin;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.common.core.util.R;
import com.yshan.common.log.annotation.SysLog;
import com.yshan.push.entity.ContentLineage;
import com.yshan.push.service.ContentLineageService;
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
 * 内容溯源表
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */
@Slf4j
@RestController
@RequestMapping("/contentlineage" )
@Tag(description = "contentlineage" , name = "内容溯源表管理" )
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class ContentLineageController {

    private final ContentLineageService contentLineageService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param contentLineage 内容溯源表
     * @return
     */
    @Operation(summary = "分页查询", description = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('push_contentlineage_view')" )
    public R getContentLineagePage(Page page, ContentLineage contentLineage) {
        return R.ok(contentLineageService.page(page, Wrappers.query(contentLineage)));
    }


    /**
     * 通过id查询内容溯源表
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id查询", description = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_contentlineage_view')" )
    public R getById(@PathVariable("id" ) Integer id) {
        return R.ok(contentLineageService.getById(id));
    }

    /**
     * 新增内容溯源表
     * @param contentLineage 内容溯源表
     * @return R
     */
    @Operation(summary = "新增内容溯源表", description = "新增内容溯源表")
    @SysLog("新增内容溯源表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('push_contentlineage_add')" )
    public R save(@RequestBody ContentLineage contentLineage) {
        return R.ok(contentLineageService.save(contentLineage));
    }

    /**
     * 修改内容溯源表
     * @param contentLineage 内容溯源表
     * @return R
     */
    @Operation(summary = "修改内容溯源表", description = "修改内容溯源表")
    @SysLog("修改内容溯源表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('push_contentlineage_edit')" )
    public R updateById(@RequestBody ContentLineage contentLineage) {
        return R.ok(contentLineageService.updateById(contentLineage));
    }

    /**
     * 通过id删除内容溯源表
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id删除内容溯源表", description = "通过id删除内容溯源表")
    @SysLog("通过id删除内容溯源表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_contentlineage_del')" )
    public R removeById(@PathVariable Integer id) {
        return R.ok(contentLineageService.removeById(id));
    }

}
