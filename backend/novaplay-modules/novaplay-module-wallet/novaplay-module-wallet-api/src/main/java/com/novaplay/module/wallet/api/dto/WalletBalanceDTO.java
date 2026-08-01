package com.novaplay.module.wallet.api.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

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
