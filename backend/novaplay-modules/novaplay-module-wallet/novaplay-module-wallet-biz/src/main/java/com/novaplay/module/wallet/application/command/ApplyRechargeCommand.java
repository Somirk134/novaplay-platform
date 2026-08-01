package com.novaplay.module.wallet.application.command;

import lombok.Data;

@Data
public class ApplyRechargeCommand {
    private Long ownerId;
    private String ownerType;
    private Long amount;
    private String payChannel;
    private String idempotentKey;
}
