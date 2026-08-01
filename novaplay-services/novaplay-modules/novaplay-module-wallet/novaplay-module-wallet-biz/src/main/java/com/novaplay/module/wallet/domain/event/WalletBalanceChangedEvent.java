package com.novaplay.module.wallet.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class WalletBalanceChangedEvent extends AbstractDomainEvent {
    private final Long accountId;
    private final Long availableAmount;
    private final Long frozenAmount;
    private final String txNo;

    public WalletBalanceChangedEvent(Long accountId, Long availableAmount, Long frozenAmount, String txNo) {
        this.accountId = accountId;
        this.availableAmount = availableAmount;
        this.frozenAmount = frozenAmount;
        this.txNo = txNo;
    }

    @Override
    public String getAggregateId() {
        return String.valueOf(accountId);
    }

    @Override
    public String getAggregateType() {
        return "Wallet";
    }
}
