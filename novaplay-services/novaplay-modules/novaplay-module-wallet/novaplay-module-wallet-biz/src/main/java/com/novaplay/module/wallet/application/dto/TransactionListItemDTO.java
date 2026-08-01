package com.novaplay.module.wallet.application.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class TransactionListItemDTO {
    private Long id;
    private String txNo;
    private String txType;
    private String direction;
    private Long amount;
    private Long balanceAfter;
    private String bizType;
    private String bizNo;
    private LocalDateTime createdAt;
}
