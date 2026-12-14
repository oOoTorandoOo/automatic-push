package com.yshan.push.controller.admin;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.common.core.util.R;
import com.yshan.common.log.annotation.SysLog;
import com.yshan.push.entity.PublishPlatform;
import com.yshan.push.service.PublishPlatformService;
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
 * 任务发布的平台表，一对多
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */
@Slf4j
@RestController
@RequestMapping("/publishplatform" )
@Tag(description = "publishplatform" , name = "任务发布的平台表，一对多管理" )
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class PublishPlatformController {

    private final PublishPlatformService publishPlatformService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param publishPlatform 任务发布的平台表，一对多
     * @return
     */
    @Operation(summary = "分页查询", description = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('push_publishplatform_view')" )
    public R getPublishPlatformPage(Page page, PublishPlatform publishPlatform) {
        return R.ok(publishPlatformService.page(page, Wrappers.query(publishPlatform)));
    }


    /**
     * 通过id查询任务发布的平台表，一对多
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id查询", description = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_publishplatform_view')" )
    public R getById(@PathVariable("id" ) Integer id) {
        return R.ok(publishPlatformService.getById(id));
    }

    /**
     * 新增任务发布的平台表，一对多
     * @param publishPlatform 任务发布的平台表，一对多
     * @return R
     */
    @Operation(summary = "新增任务发布的平台表，一对多", description = "新增任务发布的平台表，一对多")
    @SysLog("新增任务发布的平台表，一对多" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('push_publishplatform_add')" )
    public R save(@RequestBody PublishPlatform publishPlatform) {
        return R.ok(publishPlatformService.save(publishPlatform));
    }

    /**
     * 修改任务发布的平台表，一对多
     * @param publishPlatform 任务发布的平台表，一对多
     * @return R
     */
    @Operation(summary = "修改任务发布的平台表，一对多", description = "修改任务发布的平台表，一对多")
    @SysLog("修改任务发布的平台表，一对多" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('push_publishplatform_edit')" )
    public R updateById(@RequestBody PublishPlatform publishPlatform) {
        return R.ok(publishPlatformService.updateById(publishPlatform));
    }

    /**
     * 通过id删除任务发布的平台表，一对多
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id删除任务发布的平台表，一对多", description = "通过id删除任务发布的平台表，一对多")
    @SysLog("通过id删除任务发布的平台表，一对多" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_publishplatform_del')" )
    public R removeById(@PathVariable Integer id) {
        return R.ok(publishPlatformService.removeById(id));
    }

}
