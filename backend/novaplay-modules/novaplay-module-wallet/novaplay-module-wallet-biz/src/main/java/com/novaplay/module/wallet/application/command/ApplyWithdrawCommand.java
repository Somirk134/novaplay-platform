package com.novaplay.module.wallet.application.command;

import lombok.Data;

@Data
public class ApplyWithdrawCommand {
    private Long ownerId;
    private String ownerType;
    private Long amount;
    private Long bankAccountId;
    private String idempotentKey;
}
