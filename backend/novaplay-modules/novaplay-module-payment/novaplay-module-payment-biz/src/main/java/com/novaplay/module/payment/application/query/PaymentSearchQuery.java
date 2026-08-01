package com.novaplay.module.payment.application.query;

import lombok.Data;

@Data
public class PaymentSearchQuery {

    private Long userId;
    private String status;
    private String paymentNo;
    private int page;
    private int size;
}
