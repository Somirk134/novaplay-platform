package com.novaplay.module.wallet.application.command;

import lombok.Data;

@Data
public class UnfreezeBalanceCommand {
    private Long ownerId;
    private String ownerType;
    private Long orderId;
    private Long amount;
    private String idempotentKey;
}
