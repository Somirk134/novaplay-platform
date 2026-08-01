package com.novaplay.module.wallet.application.command;

import lombok.Data;

@Data
public class AdjustBalanceCommand {
    private Long accountId;
    private long amount;
    private String direction;
    private String reason;
    private String idempotentKey;
}
