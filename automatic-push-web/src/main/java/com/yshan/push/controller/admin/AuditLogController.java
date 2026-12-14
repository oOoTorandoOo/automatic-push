package com.yshan.push.controller.admin;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.common.core.util.R;
import com.yshan.common.log.annotation.SysLog;
import com.yshan.push.entity.AuditLog;
import com.yshan.push.service.AuditLogService;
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
 * 审计日志表
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */
@Slf4j
@RestController
@RequestMapping("/auditlog" )
@Tag(description = "auditlog" , name = "审计日志表管理" )
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class AuditLogController {

    private final AuditLogService auditLogService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param auditLog 审计日志表
     * @return
     */
    @Operation(summary = "分页查询", description = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('push_auditlog_view')" )
    public R getAuditLogPage(Page page, AuditLog auditLog) {
        return R.ok(auditLogService.page(page, Wrappers.query(auditLog)));
    }


    /**
     * 通过id查询审计日志表
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id查询", description = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_auditlog_view')" )
    public R getById(@PathVariable("id" ) Integer id) {
        return R.ok(auditLogService.getById(id));
    }

    /**
     * 新增审计日志表
     * @param auditLog 审计日志表
     * @return R
     */
    @Operation(summary = "新增审计日志表", description = "新增审计日志表")
    @SysLog("新增审计日志表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('push_auditlog_add')" )
    public R save(@RequestBody AuditLog auditLog) {
        return R.ok(auditLogService.save(auditLog));
    }

    /**
     * 修改审计日志表
     * @param auditLog 审计日志表
     * @return R
     */
    @Operation(summary = "修改审计日志表", description = "修改审计日志表")
    @SysLog("修改审计日志表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('push_auditlog_edit')" )
    public R updateById(@RequestBody AuditLog auditLog) {
        return R.ok(auditLogService.updateById(auditLog));
    }

    /**
     * 通过id删除审计日志表
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id删除审计日志表", description = "通过id删除审计日志表")
    @SysLog("通过id删除审计日志表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_auditlog_del')" )
    public R removeById(@PathVariable Integer id) {
        return R.ok(auditLogService.removeById(id));
    }

}
