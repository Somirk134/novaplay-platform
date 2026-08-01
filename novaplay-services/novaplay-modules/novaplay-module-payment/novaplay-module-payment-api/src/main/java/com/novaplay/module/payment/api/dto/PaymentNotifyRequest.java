package com.novaplay.module.payment.api.dto;

import lombok.Data;

@Data
public class PaymentNotifyRequest {

    private String channel;
    private String paymentNo;
    private String channelTradeNo;
    private String notifyBody;
    private String signature;
}
