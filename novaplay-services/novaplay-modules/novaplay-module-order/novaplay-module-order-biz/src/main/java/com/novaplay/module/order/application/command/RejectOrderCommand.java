package com.novaplay.module.order.application.command;

import lombok.Data;

@Data
public class RejectOrderCommand {

    private Long orderId;
    private Long companionId;
    private String reason;
}
