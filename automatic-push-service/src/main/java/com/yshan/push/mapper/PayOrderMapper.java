package com.yshan.push.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yshan.common.data.datascope.FxBaseMapper;
import com.yshan.push.dto.pay.PayRecordDTO;
import com.yshan.push.entity.PayOrder;
import com.yshan.push.params.pay.PayOrderParam;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 支付订单表
 *
 * @author Liuzl
 * @date 2025-11-02 17:59:09
 */
@Mapper
public interface PayOrderMapper extends FxBaseMapper<PayOrder> {

    IPage<PayRecordDTO> selectPayRecordList(@Param("page") Page page, @Param("param") PayOrderParam param);


}
