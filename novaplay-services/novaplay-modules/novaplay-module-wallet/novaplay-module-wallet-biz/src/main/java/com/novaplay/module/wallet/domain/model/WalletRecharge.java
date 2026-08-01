package com.novaplay.module.wallet.domain.model;

import lombok.*;
import java.time.LocalDateTime;
import com.novaplay.module.wallet.domain.enums.RechargeStatus;
import com.novaplay.module.wallet.domain.model.vo.RechargeNo;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class WalletRecharge {
    private Long id;
    private RechargeNo rechargeNo;
    private Long accountId;
    private long amount;
    private String payChannel;
    private RechargeStatus status;
    private LocalDateTime createdAt;

    public void success() {
        status = RechargeStatus.SUCCESS;
    }

}
