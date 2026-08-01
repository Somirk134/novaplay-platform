package com.novaplay.module.wallet.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class WalletFrozenEvent extends AbstractDomainEvent {
    private final Long accountId;
    private final Long amount;
    private final String freezeType;
    private final Long bizId;

    public WalletFrozenEvent(Long accountId, Long amount, String freezeType, Long bizId) {
        this.accountId = accountId;
        this.amount = amount;
        this.freezeType = freezeType;
        this.bizId = bizId;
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
