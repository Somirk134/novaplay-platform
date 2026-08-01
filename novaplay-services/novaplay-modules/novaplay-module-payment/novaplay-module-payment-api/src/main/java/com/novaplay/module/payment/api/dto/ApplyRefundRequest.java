package com.novaplay.module.payment.api.dto;

import lombok.Data;

@Data
public class ApplyRefundRequest {

    private Long orderId;
    private Long refundAmount;
    private String refundType;
    private String refundReason;
    private String idempotentKey;
}
