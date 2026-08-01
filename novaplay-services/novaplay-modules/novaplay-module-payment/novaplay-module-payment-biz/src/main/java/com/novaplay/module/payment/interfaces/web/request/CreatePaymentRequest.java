package com.novaplay.module.payment.interfaces.web.request;

import lombok.Data;

@Data
public class CreatePaymentRequest {

    private Long orderId;
    private String orderNo;
    private Long userId;
    private Long totalAmount;
    private Long payAmount;
    private Long discountAmount;
    private Long balanceAmount;
    private Long thirdAmount;
    private String payChannel;
    private String payScene;
    private String idempotentKey;
}
