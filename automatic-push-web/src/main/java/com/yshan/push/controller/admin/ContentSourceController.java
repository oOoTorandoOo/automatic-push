package com.yshan.push.controller.admin;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.common.core.util.R;
import com.yshan.common.log.annotation.SysLog;
import com.yshan.push.assets.entity.ContentSource;
import com.yshan.push.assets.service.ContentSourceService;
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
 * RSS源表,包括公共源和用户自己订阅的源
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */
@Slf4j
@RestController
@RequestMapping("/contentsource" )
@Tag(description = "contentsource" , name = "RSS源表,包括公共源和用户自己订阅的源管理" )
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class ContentSourceController {

    private final ContentSourceService contentSourceService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param contentSource RSS源表,包括公共源和用户自己订阅的源
     * @return
     */
    @Operation(summary = "分页查询", description = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('push_contentsource_view')" )
    public R getContentSourcePage(Page page, ContentSource contentSource) {
        return R.ok(contentSourceService.page(page, Wrappers.query(contentSource)));
    }


    /**
     * 通过id查询RSS源表,包括公共源和用户自己订阅的源
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id查询", description = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_contentsource_view')" )
    public R getById(@PathVariable("id" ) Integer id) {
        return R.ok(contentSourceService.getById(id));
    }

    /**
     * 新增RSS源表,包括公共源和用户自己订阅的源
     * @param contentSource RSS源表,包括公共源和用户自己订阅的源
     * @return R
     */
    @Operation(summary = "新增RSS源表,包括公共源和用户自己订阅的源", description = "新增RSS源表,包括公共源和用户自己订阅的源")
    @SysLog("新增RSS源表,包括公共源和用户自己订阅的源" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('push_contentsource_add')" )
    public R save(@RequestBody ContentSource contentSource) {
        return R.ok(contentSourceService.save(contentSource));
    }

    /**
     * 修改RSS源表,包括公共源和用户自己订阅的源
     * @param contentSource RSS源表,包括公共源和用户自己订阅的源
     * @return R
     */
    @Operation(summary = "修改RSS源表,包括公共源和用户自己订阅的源", description = "修改RSS源表,包括公共源和用户自己订阅的源")
    @SysLog("修改RSS源表,包括公共源和用户自己订阅的源" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('push_contentsource_edit')" )
    public R updateById(@RequestBody ContentSource contentSource) {
        return R.ok(contentSourceService.updateById(contentSource));
    }

    /**
     * 通过id删除RSS源表,包括公共源和用户自己订阅的源
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id删除RSS源表,包括公共源和用户自己订阅的源", description = "通过id删除RSS源表,包括公共源和用户自己订阅的源")
    @SysLog("通过id删除RSS源表,包括公共源和用户自己订阅的源" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_contentsource_del')" )
    public R removeById(@PathVariable Integer id) {
        return R.ok(contentSourceService.removeById(id));
    }

}
