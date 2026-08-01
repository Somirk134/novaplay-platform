package com.novaplay.module.wallet.api.dto;

import lombok.Data;

@Data
public class EscrowRequest {
    private Long orderId;
    private Long userId;
    private Long amount;
    private String idempotentKey;
}
