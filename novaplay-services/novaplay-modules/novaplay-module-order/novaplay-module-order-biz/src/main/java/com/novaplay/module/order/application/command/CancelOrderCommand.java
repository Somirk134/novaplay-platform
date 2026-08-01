package com.novaplay.module.order.application.command;

import lombok.Data;

@Data
public class CancelOrderCommand {

    private Long orderId;
    private Long operatorUserId;
    private String reason;
}
