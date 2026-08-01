package com.novaplay.module.order.application.command;

import lombok.Data;

@Data
public class ApplyRefundCommand {

    private Long orderId;
    private Long operatorUserId;
    private String reason;
}
