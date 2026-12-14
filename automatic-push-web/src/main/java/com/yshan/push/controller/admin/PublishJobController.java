package com.yshan.push.controller.admin;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.common.core.util.R;
import com.yshan.common.log.annotation.SysLog;
import com.yshan.push.entity.PublishJob;
import com.yshan.push.service.PublishJobService;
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
 * 发布任务表
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */
@Slf4j
@RestController
@RequestMapping("/publishjob" )
@Tag(description = "publishjob" , name = "发布任务表管理" )
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class PublishJobController {

    private final PublishJobService publishJobService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param publishJob 发布任务表
     * @return
     */
    @Operation(summary = "分页查询", description = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('push_publishjob_view')" )
    public R getPublishJobPage(Page page, PublishJob publishJob) {
        return R.ok(publishJobService.page(page, Wrappers.query(publishJob)));
    }


    /**
     * 通过id查询发布任务表
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id查询", description = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_publishjob_view')" )
    public R getById(@PathVariable("id" ) Integer id) {
        return R.ok(publishJobService.getById(id));
    }

    /**
     * 新增发布任务表
     * @param publishJob 发布任务表
     * @return R
     */
    @Operation(summary = "新增发布任务表", description = "新增发布任务表")
    @SysLog("新增发布任务表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('push_publishjob_add')" )
    public R save(@RequestBody PublishJob publishJob) {
        return R.ok(publishJobService.save(publishJob));
    }

    /**
     * 修改发布任务表
     * @param publishJob 发布任务表
     * @return R
     */
    @Operation(summary = "修改发布任务表", description = "修改发布任务表")
    @SysLog("修改发布任务表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('push_publishjob_edit')" )
    public R updateById(@RequestBody PublishJob publishJob) {
        return R.ok(publishJobService.updateById(publishJob));
    }

    /**
     * 通过id删除发布任务表
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id删除发布任务表", description = "通过id删除发布任务表")
    @SysLog("通过id删除发布任务表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_publishjob_del')" )
    public R removeById(@PathVariable Integer id) {
        return R.ok(publishJobService.removeById(id));
    }

}
