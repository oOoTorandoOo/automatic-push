package com.yshan.push.controller.admin;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.common.core.util.R;
import com.yshan.common.log.annotation.SysLog;
import com.yshan.push.entity.UsageEvent;
import com.yshan.push.service.UsageEventService;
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
 * 用量事件表
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */
@Slf4j
@RestController
@RequestMapping("/usageevent" )
@Tag(description = "usageevent" , name = "用量事件表管理" )
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class UsageEventController {

    private final UsageEventService usageEventService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param usageEvent 用量事件表
     * @return
     */
    @Operation(summary = "分页查询", description = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('push_usageevent_view')" )
    public R getUsageEventPage(Page page, UsageEvent usageEvent) {
        return R.ok(usageEventService.page(page, Wrappers.query(usageEvent)));
    }


    /**
     * 通过id查询用量事件表
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id查询", description = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_usageevent_view')" )
    public R getById(@PathVariable("id" ) Integer id) {
        return R.ok(usageEventService.getById(id));
    }

    /**
     * 新增用量事件表
     * @param usageEvent 用量事件表
     * @return R
     */
    @Operation(summary = "新增用量事件表", description = "新增用量事件表")
    @SysLog("新增用量事件表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('push_usageevent_add')" )
    public R save(@RequestBody UsageEvent usageEvent) {
        return R.ok(usageEventService.save(usageEvent));
    }

    /**
     * 修改用量事件表
     * @param usageEvent 用量事件表
     * @return R
     */
    @Operation(summary = "修改用量事件表", description = "修改用量事件表")
    @SysLog("修改用量事件表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('push_usageevent_edit')" )
    public R updateById(@RequestBody UsageEvent usageEvent) {
        return R.ok(usageEventService.updateById(usageEvent));
    }

    /**
     * 通过id删除用量事件表
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id删除用量事件表", description = "通过id删除用量事件表")
    @SysLog("通过id删除用量事件表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_usageevent_del')" )
    public R removeById(@PathVariable Integer id) {
        return R.ok(usageEventService.removeById(id));
    }

}
