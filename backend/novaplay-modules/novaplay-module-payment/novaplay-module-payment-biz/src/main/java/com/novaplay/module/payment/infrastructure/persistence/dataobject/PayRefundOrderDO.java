package com.novaplay.module.payment.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pay_refund_order")
public class PayRefundOrderDO extends BaseEntity {

    private String refundNo;
    private Long paymentId;
    private Long orderId;
    private Long refundAmount;
    private String refundType;
    private String refundReason;
    private String status;
    private String channelRefundNo;
    private String idempotentKey;
    private LocalDateTime refundedAt;
}
