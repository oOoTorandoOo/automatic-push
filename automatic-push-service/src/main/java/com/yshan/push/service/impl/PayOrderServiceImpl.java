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
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.common.core.service.impl.BaseServiceImpl;
import com.yshan.push.dto.pay.PayRecordDTO;
import com.yshan.push.entity.PayOrder;
import com.yshan.push.mapper.PayOrderMapper;
import com.yshan.push.params.pay.PayOrderParam;
import com.yshan.push.service.PayOrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 支付订单表
 *
 * @author Liuzl
 * @date 2025-11-02 17:59:09
 */
@Slf4j
@Service
public class PayOrderServiceImpl extends BaseServiceImpl<PayOrderMapper, PayOrder> implements PayOrderService {

    @Autowired
    private PayOrderMapper payOrderMapper;

    @Override
    public boolean create(PayOrder record) {
        return this.save(record);
    }

    @Override
    public boolean update(PayOrder record) {
        return this.updateById(record);
    }

    @Override
    public int deleteById(Long id) {
        return payOrderMapper.delete(new LambdaQueryWrapper<PayOrder>()
                .eq(PayOrder::getDeleteMark, 1));
    }

    @Override
    public void deleteAll(List<Long> ids) {
        for (Long id : ids) {
            deleteById(id);
        }
    }

    @Override
    public PayOrder getByProperty(String property, Object value) {
        return this.getOne(new LambdaQueryWrapper<PayOrder>()
                .eq(PayOrder::getDeleteMark, 0)
        );

    }
    @Override
    public PayOrder getByOrderNo(String orderNo) {
        return this.getOne(new LambdaQueryWrapper<PayOrder>()
                .eq(PayOrder::getDeleteMark, 0)
                .eq(PayOrder::getOrderNo, orderNo)
        );

    }

    /**
     * 查询用户是否购买过某个类别的订单
     * //支付状态为2或3
     * @param category
     * @param payStatus
     * @return
     */
    @Override
    public long getCountByCategory(int category, String payStatus) {
        Long count = payOrderMapper.selectCount(new LambdaQueryWrapper<PayOrder>()
                .eq(PayOrder::getDeleteMark, 0)
                .eq(PayOrder::getCategory, category)
                .in(PayOrder::getStatus, payStatus)
        );
        return count == null ? 0 : count;
    }
    @Override
    public long getCountByPlanCode(String planCode, String payStatus) {
        Long count = payOrderMapper.selectCount(new LambdaQueryWrapper<PayOrder>()
                .eq(PayOrder::getDeleteMark, 0)
                .eq(PayOrder::getGoodsCode, planCode)
                .in(PayOrder::getStatus, payStatus)
        );
        return count == null ? 0 : count;
    }



    /**
     * 根据外部订单号查询订单信息
     * @param transactionId
     * @return
     */
    @Override
    public PayOrder getByChannelOrderNo(String transactionId) {
        return this.getOne(new LambdaQueryWrapper<PayOrder>()
                .eq(PayOrder::getDeleteMark, 0)
//                .eq(PayOrder::getTransactionId, transactionId)
                .eq(PayOrder::getChannelOrderNo, transactionId)
        );

    }

    @Override
    public PayOrder getByOriginalTransactionIdAndGoodsCode(String originalTransactionId, String goodsCode) {
        return this.getOne(new LambdaQueryWrapper<PayOrder>()
                .eq(PayOrder::getDeleteMark, 0)
                .eq(PayOrder::getTransactionId, originalTransactionId)
                .eq(PayOrder::getGoodsCode, goodsCode)
                .eq(PayOrder::getIsFirst, 1)
        );
    }

    @Override
    public PayOrder getByOriginalAndTransactionIdAndGoodsCode(String originalTransactionId, String transactionId, String goodsCode) {
        return this.getOne(new LambdaQueryWrapper<PayOrder>()
                .eq(PayOrder::getDeleteMark, 0)
                .eq(PayOrder::getTransactionId, originalTransactionId)
                .eq(PayOrder::getChannelOrderNo, transactionId)
                .eq(PayOrder::getGoodsCode, goodsCode)
                .eq(PayOrder::getUnsubscribe, 0)
        );
    }

    /**
     * 获取支付记录列表
     */
    @Override
    public List<PayRecordDTO> getPayRecordList(PayOrderParam orderParam) {
        Page page = setPageParam(orderParam, null);
        IPage<PayRecordDTO> iPage = payOrderMapper.selectPayRecordList(page, orderParam);

        return iPage.getRecords();


    }





}
