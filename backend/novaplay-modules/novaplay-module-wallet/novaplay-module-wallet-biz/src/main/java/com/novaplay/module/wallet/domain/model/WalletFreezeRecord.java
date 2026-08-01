package com.novaplay.module.wallet.domain.model;

import lombok.*;
import java.time.LocalDateTime;
import com.novaplay.module.wallet.domain.enums.FreezeType;
import com.novaplay.module.wallet.domain.enums.FreezeStatus;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class WalletFreezeRecord {
    private Long id;
    private Long accountId;
    private long amount;
    private FreezeType freezeType;
    private Long bizId;
    private FreezeStatus status;
    private LocalDateTime createdAt;

    public void release() {
        status = FreezeStatus.RELEASED;
    }

}
