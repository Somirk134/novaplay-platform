package com.novaplay.module.wallet.interfaces.web.request;

import lombok.Data;

@Data
public class AdjustBalanceRequest {
    private long amount;
    private String direction;
    private String reason;
    private String idempotentKey;
}
