package com.novaplay.module.order.application.command;

import lombok.Data;

@Data
public class FinishServiceCommand {

    private Long orderId;
    private Long companionId;
}
