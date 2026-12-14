package com.yshan.push.controller.admin;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.common.core.util.R;
import com.yshan.common.log.annotation.SysLog;
import com.yshan.push.entity.Plan;
import com.yshan.push.service.PlanService;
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
 * 套餐表
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */
@Slf4j
@RestController
@RequestMapping("/plan" )
@Tag(description = "plan" , name = "套餐表管理" )
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class PlanController {

    private final PlanService planService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param plan 套餐表
     * @return
     */
    @Operation(summary = "分页查询", description = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('push_plan_view')" )
    public R getPlanPage(Page page, Plan plan) {
        return R.ok(planService.page(page, Wrappers.query(plan)));
    }


    /**
     * 通过id查询套餐表
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id查询", description = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_plan_view')" )
    public R getById(@PathVariable("id" ) Integer id) {
        return R.ok(planService.getById(id));
    }

    /**
     * 新增套餐表
     * @param plan 套餐表
     * @return R
     */
    @Operation(summary = "新增套餐表", description = "新增套餐表")
    @SysLog("新增套餐表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('push_plan_add')" )
    public R save(@RequestBody Plan plan) {
        return R.ok(planService.save(plan));
    }

    /**
     * 修改套餐表
     * @param plan 套餐表
     * @return R
     */
    @Operation(summary = "修改套餐表", description = "修改套餐表")
    @SysLog("修改套餐表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('push_plan_edit')" )
    public R updateById(@RequestBody Plan plan) {
        return R.ok(planService.updateById(plan));
    }

    /**
     * 通过id删除套餐表
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id删除套餐表", description = "通过id删除套餐表")
    @SysLog("通过id删除套餐表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_plan_del')" )
    public R removeById(@PathVariable Integer id) {
        return R.ok(planService.removeById(id));
    }

}
