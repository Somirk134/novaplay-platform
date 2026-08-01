package com.novaplay.module.order.application.command;

import lombok.Data;

@Data
public class CompleteOrderCommand {

    private Long orderId;
    private Long userId;
}
