package com.novaplay.module.wallet.api.dto;

import lombok.Data;

@Data
public class SettlementRequest {
    private Long orderId;
    private Long companionId;
    private Long studioId;
    private Long orderAmount;
    private Long platformFee;
    private Long studioFee;
    private Long companionIncome;
    private String idempotentKey;
}
