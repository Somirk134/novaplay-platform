package com.novaplay.module.wallet.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class WithdrawAppliedEvent extends AbstractDomainEvent {
    private final Long withdrawId;
    private final String withdrawNo;
    private final Long accountId;
    private final Long amount;

    public WithdrawAppliedEvent(Long withdrawId, String withdrawNo, Long accountId, Long amount) {
        this.withdrawId = withdrawId;
        this.withdrawNo = withdrawNo;
        this.accountId = accountId;
        this.amount = amount;
    }

    @Override
    public String getAggregateId() {
        return String.valueOf(withdrawId);
    }

    @Override
    public String getAggregateType() {
        return "Withdraw";
    }
}
