package com.novaplay.module.wallet.application.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class WalletDetailDTO {
    private Long accountId;
    private Long ownerId;
    private String ownerType;
    private Long availableAmount;
    private Long frozenAmount;
    private Long totalRecharge;
    private Long totalIncome;
    private Long totalWithdraw;
    private String status;
    private LocalDateTime createdAt;
}
