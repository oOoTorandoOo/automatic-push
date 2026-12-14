package com.yshan.push.controller.admin;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.common.core.util.R;
import com.yshan.common.log.annotation.SysLog;
import com.yshan.push.entity.VariableConfig;
import com.yshan.push.service.VariableConfigService;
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
 * 变量配置表
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */
@Slf4j
@RestController
@RequestMapping("/variableconfig" )
@Tag(description = "variableconfig" , name = "变量配置表管理" )
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class VariableConfigController {

    private final VariableConfigService variableConfigService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param variableConfig 变量配置表
     * @return
     */
    @Operation(summary = "分页查询", description = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('push_variableconfig_view')" )
    public R getVariableConfigPage(Page page, VariableConfig variableConfig) {
        return R.ok(variableConfigService.page(page, Wrappers.query(variableConfig)));
    }


    /**
     * 通过id查询变量配置表
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id查询", description = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_variableconfig_view')" )
    public R getById(@PathVariable("id" ) Integer id) {
        return R.ok(variableConfigService.getById(id));
    }

    /**
     * 新增变量配置表
     * @param variableConfig 变量配置表
     * @return R
     */
    @Operation(summary = "新增变量配置表", description = "新增变量配置表")
    @SysLog("新增变量配置表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('push_variableconfig_add')" )
    public R save(@RequestBody VariableConfig variableConfig) {
        return R.ok(variableConfigService.save(variableConfig));
    }

    /**
     * 修改变量配置表
     * @param variableConfig 变量配置表
     * @return R
     */
    @Operation(summary = "修改变量配置表", description = "修改变量配置表")
    @SysLog("修改变量配置表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('push_variableconfig_edit')" )
    public R updateById(@RequestBody VariableConfig variableConfig) {
        return R.ok(variableConfigService.updateById(variableConfig));
    }

    /**
     * 通过id删除变量配置表
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id删除变量配置表", description = "通过id删除变量配置表")
    @SysLog("通过id删除变量配置表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_variableconfig_del')" )
    public R removeById(@PathVariable Integer id) {
        return R.ok(variableConfigService.removeById(id));
    }

}
