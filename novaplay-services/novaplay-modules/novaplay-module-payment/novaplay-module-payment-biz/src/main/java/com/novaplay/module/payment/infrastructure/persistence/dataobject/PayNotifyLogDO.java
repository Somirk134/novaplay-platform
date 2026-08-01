package com.novaplay.module.payment.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pay_notify_log")
public class PayNotifyLogDO extends BaseEntity {

    private Long paymentId;
    private String notifyBody;
    private String verifyResult;
}
