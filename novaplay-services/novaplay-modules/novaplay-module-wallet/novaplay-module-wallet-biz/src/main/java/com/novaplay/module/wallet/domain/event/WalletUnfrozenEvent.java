package com.novaplay.module.wallet.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class WalletUnfrozenEvent extends AbstractDomainEvent {
    private final Long accountId;
    private final Long amount;
    private final Long bizId;

    public WalletUnfrozenEvent(Long accountId, Long amount, Long bizId) {
        this.accountId = accountId;
        this.amount = amount;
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
