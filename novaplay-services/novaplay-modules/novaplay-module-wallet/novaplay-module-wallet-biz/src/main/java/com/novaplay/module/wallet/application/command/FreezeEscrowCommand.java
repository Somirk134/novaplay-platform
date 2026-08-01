package com.novaplay.module.wallet.application.command;

import lombok.Data;

@Data
public class FreezeEscrowCommand {
    private Long orderId;
    private Long userId;
    private Long amount;
    private String idempotentKey;
}
