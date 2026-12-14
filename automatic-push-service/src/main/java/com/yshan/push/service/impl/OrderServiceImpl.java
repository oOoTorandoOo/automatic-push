/**
 * @项目名称:
 * @文件名称: ${model}Service 版本号：1.0
 * @创建日期: ${ctime}
 * <p>
 * Copyrights © 2021 瑜山网络 All rights reserved.
 * <p>
 * 注意：本内容仅限于瑜山网络科技有限公司技术内部传阅，禁止外泄以及用于其他的商业目的。
 */
package com.yshan.push.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import com.yshan.common.core.web.param.QueryParam;
import com.yshan.common.core.web.vo.Paging;
import com.yshan.common.core.service.impl.BaseServiceImpl;
import com.yshan.push.entity.Order;
import com.yshan.push.mapper.OrderMapper;
import com.yshan.push.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.util.List;

/**
 * 订单表
 *
 * @author Liuzl
 * @date 2026-11-23 16:46:50
 */
@Slf4j
@Service
public class OrderServiceImpl extends BaseServiceImpl<OrderMapper, Order> implements OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Override
    public boolean create(Order record) {
        return this.save(record);
    }

    @Override
    public boolean update(Order record) {
        return this.updateById(record);
    }

    @Override
    public int deleteById(Long id) {
        return orderMapper.delete(new LambdaQueryWrapper<Order>()
                .eq(Order::getDeleteMark, 1));
    }

    @Override
    public void deleteAll(List<Long> ids) {
        for (Long id : ids) {
            deleteById(id);
        }
    }

    @Override
    public Order getByProperty(String property, Object value) {
        return this.getOne(new LambdaQueryWrapper<Order>()
                .eq(Order::getDeleteMark, 0)
        );

    }

    @Override
    public Order getByOriginalTransactionIdAndPlanCode(String originalTransactionId, String planId) {
        return this.getOne(new LambdaQueryWrapper<Order>()
                .eq(Order::getDeleteMark, 0)
                .eq(Order::getTransactionId, originalTransactionId)
                .eq(Order::getPlanId, Integer.valueOf(planId))
        );
    }



}
