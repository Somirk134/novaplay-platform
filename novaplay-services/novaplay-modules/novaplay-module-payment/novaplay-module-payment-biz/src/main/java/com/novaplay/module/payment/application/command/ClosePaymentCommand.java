package com.novaplay.module.payment.application.command;

import lombok.Data;

@Data
public class ClosePaymentCommand {

    private Long orderId;
    private String reason;
}
