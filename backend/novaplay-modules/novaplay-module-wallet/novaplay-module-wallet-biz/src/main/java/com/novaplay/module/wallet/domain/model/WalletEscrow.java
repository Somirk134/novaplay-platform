package com.novaplay.module.wallet.domain.model;

import lombok.*;
import java.time.LocalDateTime;
import com.novaplay.module.wallet.domain.enums.EscrowStatus;
import com.novaplay.module.wallet.domain.enums.WalletErrorCode;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class WalletEscrow {
    private Long id;
    private Long orderId;
    private Long userId;
    private long escrowAmount;
    private EscrowStatus status;
    private LocalDateTime settledAt;
    private LocalDateTime createdAt;

    public void settle(LocalDateTime at) {
        if (status != EscrowStatus.ESCROWED) {
            throw new com.novaplay.common.exception.BusinessException(WalletErrorCode.INVALID_WALLET_STATUS);
        }
        status = EscrowStatus.SETTLED;
        settledAt = at;
    }

    public void refund() {
        if (status != EscrowStatus.ESCROWED) {
            throw new com.novaplay.common.exception.BusinessException(WalletErrorCode.INVALID_WALLET_STATUS);
        }
        status = EscrowStatus.REFUNDED;
    }

}
