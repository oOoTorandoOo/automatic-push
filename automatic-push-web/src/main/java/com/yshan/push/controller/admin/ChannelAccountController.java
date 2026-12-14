package com.yshan.push.controller.admin;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.common.core.util.R;
import com.yshan.common.log.annotation.SysLog;
import com.yshan.push.entity.ChannelAccount;
import com.yshan.push.service.ChannelAccountService;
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
 * 平台账号绑定表
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */
@Slf4j
@RestController
@RequestMapping("/channelaccount" )
@Tag(description = "channelaccount" , name = "平台账号绑定表管理" )
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class ChannelAccountController {

    private final ChannelAccountService channelAccountService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param channelAccount 平台账号绑定表
     * @return
     */
    @Operation(summary = "分页查询", description = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('push_channelaccount_view')" )
    public R getChannelAccountPage(Page page, ChannelAccount channelAccount) {
        return R.ok(channelAccountService.page(page, Wrappers.query(channelAccount)));
    }


    /**
     * 通过id查询平台账号绑定表
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id查询", description = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_channelaccount_view')" )
    public R getById(@PathVariable("id" ) Integer id) {
        return R.ok(channelAccountService.getById(id));
    }

    /**
     * 新增平台账号绑定表
     * @param channelAccount 平台账号绑定表
     * @return R
     */
    @Operation(summary = "新增平台账号绑定表", description = "新增平台账号绑定表")
    @SysLog("新增平台账号绑定表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('push_channelaccount_add')" )
    public R save(@RequestBody ChannelAccount channelAccount) {
        return R.ok(channelAccountService.save(channelAccount));
    }

    /**
     * 修改平台账号绑定表
     * @param channelAccount 平台账号绑定表
     * @return R
     */
    @Operation(summary = "修改平台账号绑定表", description = "修改平台账号绑定表")
    @SysLog("修改平台账号绑定表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('push_channelaccount_edit')" )
    public R updateById(@RequestBody ChannelAccount channelAccount) {
        return R.ok(channelAccountService.updateById(channelAccount));
    }

    /**
     * 通过id删除平台账号绑定表
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id删除平台账号绑定表", description = "通过id删除平台账号绑定表")
    @SysLog("通过id删除平台账号绑定表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_channelaccount_del')" )
    public R removeById(@PathVariable Integer id) {
        return R.ok(channelAccountService.removeById(id));
    }

}
