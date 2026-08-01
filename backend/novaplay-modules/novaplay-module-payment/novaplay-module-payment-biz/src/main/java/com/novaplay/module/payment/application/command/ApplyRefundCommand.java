package com.novaplay.module.payment.application.command;

import com.novaplay.module.payment.domain.enums.RefundType;
import lombok.Data;

@Data
public class ApplyRefundCommand {

    private Long orderId;
    private Long refundAmount;
    private RefundType refundType;
    private String refundReason;
    private String idempotentKey;
}
