package com.yshan.push.controller.admin;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.common.core.util.R;
import com.yshan.common.log.annotation.SysLog;
import com.yshan.push.entity.Order;
import com.yshan.push.service.OrderService;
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
 * 订单表
 *
 * @author Liuzl
 * @date 2026-11-24 20:29:01
 */
@Slf4j
@RestController
@RequestMapping("/order" )
@Tag(description = "order" , name = "订单表管理" )
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
@SecurityRequirement(name = HttpHeaders.AUTHORIZATION)
public class OrderController {

    private final OrderService orderService;

    /**
     * 分页查询
     * @param page 分页对象
     * @param order 订单表
     * @return
     */
    @Operation(summary = "分页查询", description = "分页查询")
    @GetMapping("/page" )
    @PreAuthorize("@pms.hasPermission('push_order_view')" )
    public R getOrderPage(Page page, Order order) {
        return R.ok(orderService.page(page, Wrappers.query(order)));
    }


    /**
     * 通过id查询订单表
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id查询", description = "通过id查询")
    @GetMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_order_view')" )
    public R getById(@PathVariable("id" ) Integer id) {
        return R.ok(orderService.getById(id));
    }

    /**
     * 新增订单表
     * @param order 订单表
     * @return R
     */
    @Operation(summary = "新增订单表", description = "新增订单表")
    @SysLog("新增订单表" )
    @PostMapping
    @PreAuthorize("@pms.hasPermission('push_order_add')" )
    public R save(@RequestBody Order order) {
        return R.ok(orderService.save(order));
    }

    /**
     * 修改订单表
     * @param order 订单表
     * @return R
     */
    @Operation(summary = "修改订单表", description = "修改订单表")
    @SysLog("修改订单表" )
    @PutMapping
    @PreAuthorize("@pms.hasPermission('push_order_edit')" )
    public R updateById(@RequestBody Order order) {
        return R.ok(orderService.updateById(order));
    }

    /**
     * 通过id删除订单表
     * @param id id
     * @return R
     */
    @Operation(summary = "通过id删除订单表", description = "通过id删除订单表")
    @SysLog("通过id删除订单表" )
    @DeleteMapping("/{id}" )
    @PreAuthorize("@pms.hasPermission('push_order_del')" )
    public R removeById(@PathVariable Integer id) {
        return R.ok(orderService.removeById(id));
    }

}
