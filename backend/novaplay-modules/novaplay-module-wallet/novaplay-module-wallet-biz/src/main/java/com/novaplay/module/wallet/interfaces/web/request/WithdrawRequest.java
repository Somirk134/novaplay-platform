package com.novaplay.module.wallet.interfaces.web.request;

import lombok.Data;

@Data
public class WithdrawRequest {
    private Long ownerId;
    private String ownerType;
    private Long amount;
    private Long bankAccountId;
    private String idempotentKey;
}
