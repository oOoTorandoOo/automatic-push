package com.yshan.push.controller.admin;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.common.core.util.R;
import com.yshan.common.log.annotation.SysLog;
import com.yshan.push.entity.UserInfo;
import com.yshan.push.service.UserInfoService;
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
 * 用户表
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */
@Slf4j
@RestController
@RequestMapping("/userinfo" )
@Tag(description = "userinfo" , name = "用户表管理" )
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class UserInfoController {

    private final UserInfoService userInfoService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param userInfo 用户表
     * @return
     */
    @Operation(summary = "分页查询", description = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('push_userinfo_view')" )
    public R getUserInfoPage(Page page, UserInfo userInfo) {
        return R.ok(userInfoService.page(page, Wrappers.query(userInfo)));
    }


    /**
     * 通过id查询用户表
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id查询", description = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_userinfo_view')" )
    public R getById(@PathVariable("id" ) Integer id) {
        return R.ok(userInfoService.getById(id));
    }

    /**
     * 新增用户表
     * @param userInfo 用户表
     * @return R
     */
    @Operation(summary = "新增用户表", description = "新增用户表")
    @SysLog("新增用户表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('push_userinfo_add')" )
    public R save(@RequestBody UserInfo userInfo) {
        return R.ok(userInfoService.save(userInfo));
    }

    /**
     * 修改用户表
     * @param userInfo 用户表
     * @return R
     */
    @Operation(summary = "修改用户表", description = "修改用户表")
    @SysLog("修改用户表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('push_userinfo_edit')" )
    public R updateById(@RequestBody UserInfo userInfo) {
        return R.ok(userInfoService.updateById(userInfo));
    }

    /**
     * 通过id删除用户表
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id删除用户表", description = "通过id删除用户表")
    @SysLog("通过id删除用户表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_userinfo_del')" )
    public R removeById(@PathVariable Integer id) {
        return R.ok(userInfoService.removeById(id));
    }

}
