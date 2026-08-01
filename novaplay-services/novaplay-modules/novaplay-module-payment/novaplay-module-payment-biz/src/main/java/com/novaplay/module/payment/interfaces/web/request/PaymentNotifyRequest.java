package com.novaplay.module.payment.interfaces.web.request;

import lombok.Data;

@Data
public class PaymentNotifyRequest {

    private String paymentNo;
    private String channelTradeNo;
    private String notifyBody;
    private String signature;
}
