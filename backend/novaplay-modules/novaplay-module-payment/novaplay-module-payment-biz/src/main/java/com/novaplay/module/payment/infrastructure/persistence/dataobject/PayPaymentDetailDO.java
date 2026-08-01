package com.novaplay.module.payment.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pay_payment_detail")
public class PayPaymentDetailDO extends BaseEntity {

    private Long paymentId;
    private String payType;
    private Long amount;
    private Long refId;
    private String status;
}
