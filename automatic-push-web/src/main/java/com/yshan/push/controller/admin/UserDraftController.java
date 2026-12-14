package com.yshan.push.controller.admin;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.common.core.util.R;
import com.yshan.common.log.annotation.SysLog;
import com.yshan.push.entity.UserDraft;
import com.yshan.push.service.UserDraftService;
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
 * 用户草稿表
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */
@Slf4j
@RestController
@RequestMapping("/userdraft" )
@Tag(description = "userdraft" , name = "用户草稿表管理" )
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class UserDraftController {

    private final UserDraftService userDraftService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param userDraft 用户草稿表
     * @return
     */
    @Operation(summary = "分页查询", description = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('push_userdraft_view')" )
    public R getUserDraftPage(Page page, UserDraft userDraft) {
        return R.ok(userDraftService.page(page, Wrappers.query(userDraft)));
    }


    /**
     * 通过id查询用户草稿表
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id查询", description = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_userdraft_view')" )
    public R getById(@PathVariable("id" ) Integer id) {
        return R.ok(userDraftService.getById(id));
    }

    /**
     * 新增用户草稿表
     * @param userDraft 用户草稿表
     * @return R
     */
    @Operation(summary = "新增用户草稿表", description = "新增用户草稿表")
    @SysLog("新增用户草稿表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('push_userdraft_add')" )
    public R save(@RequestBody UserDraft userDraft) {
        return R.ok(userDraftService.save(userDraft));
    }

    /**
     * 修改用户草稿表
     * @param userDraft 用户草稿表
     * @return R
     */
    @Operation(summary = "修改用户草稿表", description = "修改用户草稿表")
    @SysLog("修改用户草稿表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('push_userdraft_edit')" )
    public R updateById(@RequestBody UserDraft userDraft) {
        return R.ok(userDraftService.updateById(userDraft));
    }

    /**
     * 通过id删除用户草稿表
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id删除用户草稿表", description = "通过id删除用户草稿表")
    @SysLog("通过id删除用户草稿表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_userdraft_del')" )
    public R removeById(@PathVariable Integer id) {
        return R.ok(userDraftService.removeById(id));
    }

}
