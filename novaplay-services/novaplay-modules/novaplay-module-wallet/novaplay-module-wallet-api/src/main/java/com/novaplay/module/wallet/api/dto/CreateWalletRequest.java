package com.novaplay.module.wallet.api.dto;

import lombok.Data;

@Data
public class CreateWalletRequest {
    private Long ownerId;
    private String ownerType;
}
