package com.novaplay.module.wallet.domain.model;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class WalletSettlement {
    private Long id;
    private Long orderId;
    private Long companionId;
    private long orderAmount;
    private long platformFee;
    private long studioFee;
    private long companionIncome;
    private LocalDateTime createdAt;

}
