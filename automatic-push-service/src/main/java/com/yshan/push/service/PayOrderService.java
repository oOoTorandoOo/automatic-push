/**
 * @项目名称:
 * @文件名称: ${model}Service 版本号：1.0
 * @创建日期: ${ctime}
 * <p>
 * Copyrights © 2021 瑜山网络 All rights reserved.
 * <p>
 * 注意：本内容仅限于瑜山网络科技有限公司技术内部传阅，禁止外泄以及用于其他的商业目的。
 */
package com.yshan.push.service;

import com.yshan.common.core.service.BaseService;
import com.yshan.push.dto.pay.PayRecordDTO;
import com.yshan.push.entity.PayOrder;
import com.yshan.push.params.pay.PayOrderParam;

import java.util.List;

/**
 * 支付订单表
 *
 * @author Liuzl
 * @date 2025-11-02 17:59:09
 */
public interface PayOrderService extends BaseService<PayOrder> {

    boolean create(PayOrder record);

    boolean update(PayOrder record);

    int deleteById(Long id);

    void deleteAll(List<Long> ids);

    /**
     * 根据属性获取信息
     * @param property 表字段名，如：id，code等
     * @param value 字段值
     * @return
    */
    PayOrder getByProperty(String property, Object value);

    PayOrder getByOrderNo(String orderNo);

    /**
     * 查询用户某个类别的订单列表
     * @param category
     * @param payStatus
     * @return
     */
    long getCountByCategory(int category, String payStatus);

    long getCountByPlanCode(String planCode, String payStatus);

    /**
     * 根据渠道订单号获取订单信息
     * @param channelOrderNo
     * @return
     */
    PayOrder getByChannelOrderNo(String channelOrderNo);

    /**
     * 获取首次购买的订单信息
     * @param originalTransactionId
     * @param goodsCode
     * @return
     */
    PayOrder getByOriginalTransactionIdAndGoodsCode(String originalTransactionId, String goodsCode);
    PayOrder getByOriginalAndTransactionIdAndGoodsCode(String originalTransactionId, String transactionId, String goodsCode);

    List<PayRecordDTO> getPayRecordList(PayOrderParam orderParam);

}
