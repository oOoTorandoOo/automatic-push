package com.yshan.push.controller.admin;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.common.core.util.R;
import com.yshan.common.log.annotation.SysLog;
import com.yshan.push.entity.PublishAttempt;
import com.yshan.push.service.PublishAttemptService;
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
 * 发布尝试表
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */
@Slf4j
@RestController
@RequestMapping("/publishattempt" )
@Tag(description = "publishattempt" , name = "发布尝试表管理" )
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class PublishAttemptController {

    private final PublishAttemptService publishAttemptService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param publishAttempt 发布尝试表
     * @return
     */
    @Operation(summary = "分页查询", description = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('push_publishattempt_view')" )
    public R getPublishAttemptPage(Page page, PublishAttempt publishAttempt) {
        return R.ok(publishAttemptService.page(page, Wrappers.query(publishAttempt)));
    }


    /**
     * 通过id查询发布尝试表
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id查询", description = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_publishattempt_view')" )
    public R getById(@PathVariable("id" ) Integer id) {
        return R.ok(publishAttemptService.getById(id));
    }

    /**
     * 新增发布尝试表
     * @param publishAttempt 发布尝试表
     * @return R
     */
    @Operation(summary = "新增发布尝试表", description = "新增发布尝试表")
    @SysLog("新增发布尝试表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('push_publishattempt_add')" )
    public R save(@RequestBody PublishAttempt publishAttempt) {
        return R.ok(publishAttemptService.save(publishAttempt));
    }

    /**
     * 修改发布尝试表
     * @param publishAttempt 发布尝试表
     * @return R
     */
    @Operation(summary = "修改发布尝试表", description = "修改发布尝试表")
    @SysLog("修改发布尝试表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('push_publishattempt_edit')" )
    public R updateById(@RequestBody PublishAttempt publishAttempt) {
        return R.ok(publishAttemptService.updateById(publishAttempt));
    }

    /**
     * 通过id删除发布尝试表
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id删除发布尝试表", description = "通过id删除发布尝试表")
    @SysLog("通过id删除发布尝试表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_publishattempt_del')" )
    public R removeById(@PathVariable Integer id) {
        return R.ok(publishAttemptService.removeById(id));
    }

}
