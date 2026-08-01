package com.novaplay.module.payment.application.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class PaymentListItemDTO {

    private Long paymentId;
    private String paymentNo;
    private Long orderId;
    private Long userId;
    private Long payAmount;
    private String payChannel;
    private String status;
    private LocalDateTime paidAt;
    private LocalDateTime createdAt;
}
