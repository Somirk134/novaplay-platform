package com.novaplay.module.wallet.application.command;

import lombok.Data;

@Data
public class CreateWalletCommand {
    private Long ownerId;
    private String ownerType;
}
