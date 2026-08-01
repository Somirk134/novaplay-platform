package com.novaplay.module.order.application.command;

import lombok.Data;

@Data
public class AcceptOrderCommand {

    private Long orderId;
    private Long companionId;
}
