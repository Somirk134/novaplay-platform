package com.novaplay.module.wallet.application.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class WithdrawDetailDTO {
    private Long withdrawId;
    private String withdrawNo;
    private Long accountId;
    private Long bankAccountId;
    private Long amount;
    private Long fee;
    private String status;
    private String auditStatus;
    private LocalDateTime createdAt;
}
