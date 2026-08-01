package com.novaplay.module.order.application.command;

import lombok.Data;

@Data
public class CloseOrderCommand {

    private Long orderId;
    private String reason;
}
