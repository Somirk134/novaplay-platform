package com.novaplay.module.payment.api.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class RefundDTO {

    private Long id;
    private String refundNo;
    private Long paymentId;
    private Long orderId;
    private Long refundAmount;
    private String refundType;
    private String refundReason;
    private String status;
    private String channelRefundNo;
    private LocalDateTime refundedAt;
    private LocalDateTime createdAt;
}
