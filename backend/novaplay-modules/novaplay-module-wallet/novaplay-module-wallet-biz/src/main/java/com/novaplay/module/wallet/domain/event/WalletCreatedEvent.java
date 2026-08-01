package com.novaplay.module.wallet.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class WalletCreatedEvent extends AbstractDomainEvent {
    private final Long accountId;
    private final Long ownerId;
    private final String ownerType;

    public WalletCreatedEvent(Long accountId, Long ownerId, String ownerType) {
        this.accountId = accountId;
        this.ownerId = ownerId;
        this.ownerType = ownerType;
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
