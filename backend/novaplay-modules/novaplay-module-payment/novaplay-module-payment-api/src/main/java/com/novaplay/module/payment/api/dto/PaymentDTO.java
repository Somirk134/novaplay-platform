package com.novaplay.module.payment.api.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class PaymentDTO {

    private Long id;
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
    private LocalDateTime paidAt;
    private LocalDateTime expireAt;
    private LocalDateTime createdAt;
}
