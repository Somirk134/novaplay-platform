package com.novaplay.module.wallet.api.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class WithdrawDTO {
    private Long id;
    private String withdrawNo;
    private Long accountId;
    private Long amount;
    private Long fee;
    private Long bankAccountId;
    private String status;
    private String auditStatus;
    private LocalDateTime createdAt;
}
