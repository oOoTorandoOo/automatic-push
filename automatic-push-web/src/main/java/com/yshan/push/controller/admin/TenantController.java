package com.yshan.push.controller.admin;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.common.core.util.R;
import com.yshan.common.log.annotation.SysLog;
import com.yshan.push.entity.Tenant;
import com.yshan.push.service.TenantService;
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
 * 租户表
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */
@Slf4j
@RestController
@RequestMapping("/tenant" )
@Tag(description = "tenant" , name = "租户表管理" )
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class TenantController {

    private final TenantService tenantService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param tenant 租户表
     * @return
     */
    @Operation(summary = "分页查询", description = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('push_tenant_view')" )
    public R getTenantPage(Page page, Tenant tenant) {
        return R.ok(tenantService.page(page, Wrappers.query(tenant)));
    }


    /**
     * 通过id查询租户表
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id查询", description = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_tenant_view')" )
    public R getById(@PathVariable("id" ) Integer id) {
        return R.ok(tenantService.getById(id));
    }

    /**
     * 新增租户表
     * @param tenant 租户表
     * @return R
     */
    @Operation(summary = "新增租户表", description = "新增租户表")
    @SysLog("新增租户表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('push_tenant_add')" )
    public R save(@RequestBody Tenant tenant) {
        return R.ok(tenantService.save(tenant));
    }

    /**
     * 修改租户表
     * @param tenant 租户表
     * @return R
     */
    @Operation(summary = "修改租户表", description = "修改租户表")
    @SysLog("修改租户表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('push_tenant_edit')" )
    public R updateById(@RequestBody Tenant tenant) {
        return R.ok(tenantService.updateById(tenant));
    }

    /**
     * 通过id删除租户表
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id删除租户表", description = "通过id删除租户表")
    @SysLog("通过id删除租户表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_tenant_del')" )
    public R removeById(@PathVariable Integer id) {
        return R.ok(tenantService.removeById(id));
    }

}
