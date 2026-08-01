package com.novaplay.module.payment.application.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class PaymentDetailDTO {

    private Long paymentId;
    private String paymentNo;
    private Long orderId;
    private Long userId;
    private Long totalAmount;
    private Long payAmount;
    private Long discountAmount;
    private Long balanceAmount;
    private Long thirdAmount;
    private String payChannel;
    private String payScene;
    private String status;
    private String channelTradeNo;
    private LocalDateTime paidAt;
    private LocalDateTime expireAt;
    private LocalDateTime createdAt;
    private List<PaymentDetailLineDTO> details;

    @Data
    @Builder
    public static class PaymentDetailLineDTO {
        private Long id;
        private String payType;
        private Long amount;
        private Long refId;
        private String status;
    }
}
