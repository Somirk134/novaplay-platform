package com.novaplay.module.payment.interfaces.web.request;

import lombok.Data;

@Data
public class ApplyRefundRequest {

    private Long refundAmount;
    private String refundType;
    private String refundReason;
    private String idempotentKey;
}
