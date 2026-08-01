package com.novaplay.module.wallet.api.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class RechargeDTO {
    private String id;
    private String rechargeNo;
    private Long accountId;
    private Long amount;
    private String payChannel;
    private String status;
    private LocalDateTime createdAt;
}
