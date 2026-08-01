package com.novaplay.module.payment.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pay_payment_order")
public class PayPaymentOrderDO extends BaseEntity {

    private String paymentNo;
    private Long orderId;
    private Long userId;
    private Long totalAmount;
    private Long payAmount;
    private Long discountAmount;
    private Long balanceAmount;
    private Long thirdAmount;
    private String payChannel;
    private String status;
    private String channelTradeNo;
    private String idempotentKey;
    private LocalDateTime paidAt;
    private LocalDateTime expireAt;
}
