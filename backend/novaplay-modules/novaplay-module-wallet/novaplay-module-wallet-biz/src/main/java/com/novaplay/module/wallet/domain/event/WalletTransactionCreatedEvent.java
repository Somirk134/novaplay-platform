package com.novaplay.module.wallet.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class WalletTransactionCreatedEvent extends AbstractDomainEvent {
    private final Long transactionId;
    private final String txNo;
    private final Long accountId;
    private final String txType;
    private final Long amount;

    public WalletTransactionCreatedEvent(Long transactionId, String txNo, Long accountId, String txType, Long amount) {
        this.transactionId = transactionId;
        this.txNo = txNo;
        this.accountId = accountId;
        this.txType = txType;
        this.amount = amount;
    }

    @Override
    public String getAggregateId() {
        return String.valueOf(transactionId);
    }

    @Override
    public String getAggregateType() {
        return "WalletTransaction";
    }
}
