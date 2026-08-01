package com.novaplay.module.payment.application.command;

import lombok.Data;

@Data
public class HandlePaymentNotifyCommand {

    private String channel;
    private String paymentNo;
    private String channelTradeNo;
    private String notifyBody;
    private String signature;
    private boolean refundNotify;
}
