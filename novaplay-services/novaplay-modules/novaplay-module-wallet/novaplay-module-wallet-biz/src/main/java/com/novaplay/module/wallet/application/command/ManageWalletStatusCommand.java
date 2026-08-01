package com.novaplay.module.wallet.application.command;

import lombok.Data;

@Data
public class ManageWalletStatusCommand {
    private Long accountId;
    private String action;
}
