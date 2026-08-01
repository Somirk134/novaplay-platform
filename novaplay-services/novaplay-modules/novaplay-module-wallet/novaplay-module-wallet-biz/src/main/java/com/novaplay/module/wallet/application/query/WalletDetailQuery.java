package com.novaplay.module.wallet.application.query;

import lombok.Data;

@Data
public class WalletDetailQuery {
    private Long accountId;
    private Long ownerId;
    private String ownerType;
}
