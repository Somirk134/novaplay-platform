package com.novaplay.module.wallet.application.command;

import lombok.Data;

@Data
public class ReleaseEscrowCommand {
    private Long orderId;
}
