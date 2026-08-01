package com.novaplay.module.wallet.application.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class WalletBalanceDTO {
    private Long accountId;
    private Long ownerId;
    private String ownerType;
    private Long availableAmount;
    private Long frozenAmount;
    private String status;
}
