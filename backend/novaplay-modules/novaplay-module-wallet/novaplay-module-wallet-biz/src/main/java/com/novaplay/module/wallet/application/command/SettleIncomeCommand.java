package com.novaplay.module.wallet.application.command;

import lombok.Data;

@Data
public class SettleIncomeCommand {
    private Long orderId;
    private Long companionId;
    private Long studioId;
    private Long orderAmount;
    private Long platformFee;
    private Long studioFee;
    private Long companionIncome;
    private String idempotentKey;
}
