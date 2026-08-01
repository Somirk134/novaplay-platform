package com.novaplay.module.wallet.api.dto;

import lombok.Data;

@Data
public class FreezeBalanceRequest {
    private Long ownerId;
    private String ownerType;
    private Long orderId;
    private Long amount;
    private String freezeType;
    private String idempotentKey;
}
