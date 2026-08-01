package com.novaplay.module.payment.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.payment.infrastructure.persistence.dataobject.PayPaymentOrderDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PayPaymentOrderMapper extends BaseMapper<PayPaymentOrderDO> {
}
