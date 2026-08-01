package com.novaplay.module.wallet.domain.model;

import com.novaplay.module.wallet.domain.enums.TxDirection;
import com.novaplay.module.wallet.domain.enums.TxType;
import com.novaplay.module.wallet.domain.model.vo.TxNo;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class WalletTransaction {
    private Long id;
    private TxNo txNo;
    private Long accountId;
    private TxType txType;
    private TxDirection direction;
    private long amount;
    private long balanceBefore;
    private long balanceAfter;
    private String bizType;
    private Long bizId;
    private String bizNo;
    private LocalDateTime createdAt;
}
