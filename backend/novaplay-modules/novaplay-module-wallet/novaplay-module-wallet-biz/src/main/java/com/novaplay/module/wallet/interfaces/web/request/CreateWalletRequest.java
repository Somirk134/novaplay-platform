package com.novaplay.module.wallet.interfaces.web.request;

import lombok.Data;

@Data
public class CreateWalletRequest {
    private Long ownerId;
    private String ownerType;
}
