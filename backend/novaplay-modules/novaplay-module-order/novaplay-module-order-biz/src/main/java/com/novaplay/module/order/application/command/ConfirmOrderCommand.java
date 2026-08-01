package com.novaplay.module.order.application.command;

import lombok.Data;

@Data
public class ConfirmOrderCommand {

    private Long orderId;
    private Long userId;
}
