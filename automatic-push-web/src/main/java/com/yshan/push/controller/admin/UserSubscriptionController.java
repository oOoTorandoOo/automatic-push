package com.yshan.push.controller.admin;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.common.core.util.R;
import com.yshan.common.log.annotation.SysLog;
import com.yshan.push.entity.UserSubscription;
import com.yshan.push.service.UserSubscriptionService;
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
 * 订阅表
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */
@Slf4j
@RestController
@RequestMapping("/usersubscription" )
@Tag(description = "usersubscription" , name = "订阅表管理" )
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class UserSubscriptionController {

    private final UserSubscriptionService userSubscriptionService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param userSubscription 订阅表
     * @return
     */
    @Operation(summary = "分页查询", description = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('push_usersubscription_view')" )
    public R getUserSubscriptionPage(Page page, UserSubscription userSubscription) {
        return R.ok(userSubscriptionService.page(page, Wrappers.query(userSubscription)));
    }


    /**
     * 通过id查询订阅表
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id查询", description = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_usersubscription_view')" )
    public R getById(@PathVariable("id" ) Integer id) {
        return R.ok(userSubscriptionService.getById(id));
    }

    /**
     * 新增订阅表
     * @param userSubscription 订阅表
     * @return R
     */
    @Operation(summary = "新增订阅表", description = "新增订阅表")
    @SysLog("新增订阅表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('push_usersubscription_add')" )
    public R save(@RequestBody UserSubscription userSubscription) {
        return R.ok(userSubscriptionService.save(userSubscription));
    }

    /**
     * 修改订阅表
     * @param userSubscription 订阅表
     * @return R
     */
    @Operation(summary = "修改订阅表", description = "修改订阅表")
    @SysLog("修改订阅表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('push_usersubscription_edit')" )
    public R updateById(@RequestBody UserSubscription userSubscription) {
        return R.ok(userSubscriptionService.updateById(userSubscription));
    }

    /**
     * 通过id删除订阅表
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id删除订阅表", description = "通过id删除订阅表")
    @SysLog("通过id删除订阅表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_usersubscription_del')" )
    public R removeById(@PathVariable Integer id) {
        return R.ok(userSubscriptionService.removeById(id));
    }

}
