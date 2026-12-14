package com.yshan.push.controller.admin;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.common.core.util.R;
import com.yshan.common.log.annotation.SysLog;
import com.yshan.push.assets.entity.UserContentSource;
import com.yshan.push.assets.service.UserContentSourceService;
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
 * 租户订阅的RSS源关系表
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */
@Slf4j
@RestController
@RequestMapping("/usercontentsource" )
@Tag(description = "usercontentsource" , name = "租户订阅的RSS源关系表管理" )
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class UserContentSourceController {

    private final UserContentSourceService userContentSourceService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param userContentSource 租户订阅的RSS源关系表
     * @return
     */
    @Operation(summary = "分页查询", description = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('push_usercontentsource_view')" )
    public R getUserContentSourcePage(Page page, UserContentSource userContentSource) {
        return R.ok(userContentSourceService.page(page, Wrappers.query(userContentSource)));
    }


    /**
     * 通过id查询租户订阅的RSS源关系表
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id查询", description = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_usercontentsource_view')" )
    public R getById(@PathVariable("id" ) Integer id) {
        return R.ok(userContentSourceService.getById(id));
    }

    /**
     * 新增租户订阅的RSS源关系表
     * @param userContentSource 租户订阅的RSS源关系表
     * @return R
     */
    @Operation(summary = "新增租户订阅的RSS源关系表", description = "新增租户订阅的RSS源关系表")
    @SysLog("新增租户订阅的RSS源关系表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('push_usercontentsource_add')" )
    public R save(@RequestBody UserContentSource userContentSource) {
        return R.ok(userContentSourceService.save(userContentSource));
    }

    /**
     * 修改租户订阅的RSS源关系表
     * @param userContentSource 租户订阅的RSS源关系表
     * @return R
     */
    @Operation(summary = "修改租户订阅的RSS源关系表", description = "修改租户订阅的RSS源关系表")
    @SysLog("修改租户订阅的RSS源关系表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('push_usercontentsource_edit')" )
    public R updateById(@RequestBody UserContentSource userContentSource) {
        return R.ok(userContentSourceService.updateById(userContentSource));
    }

    /**
     * 通过id删除租户订阅的RSS源关系表
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id删除租户订阅的RSS源关系表", description = "通过id删除租户订阅的RSS源关系表")
    @SysLog("通过id删除租户订阅的RSS源关系表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_usercontentsource_del')" )
    public R removeById(@PathVariable Integer id) {
        return R.ok(userContentSourceService.removeById(id));
    }

}
