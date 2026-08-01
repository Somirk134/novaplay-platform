package com.novaplay.module.wallet.interfaces.web.request;

import lombok.Data;

@Data
public class RechargeRequest {
    private Long ownerId;
    private String ownerType;
    private Long amount;
    private String payChannel;
    private String idempotentKey;
}
