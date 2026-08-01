package com.novaplay.module.wallet.api.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class WalletTransactionDTO {
    private Long id;
    private String txNo;
    private Long accountId;
    private String txType;
    private String direction;
    private Long amount;
    private Long balanceBefore;
    private Long balanceAfter;
    private String bizType;
    private Long bizId;
    private String bizNo;
    private LocalDateTime createdAt;
}
