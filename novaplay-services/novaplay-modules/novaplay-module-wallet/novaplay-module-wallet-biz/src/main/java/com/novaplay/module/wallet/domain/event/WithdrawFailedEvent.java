package com.novaplay.module.wallet.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class WithdrawFailedEvent extends AbstractDomainEvent {
    private final Long withdrawId;
    private final String withdrawNo;
    private final Long accountId;

    public WithdrawFailedEvent(Long withdrawId, String withdrawNo, Long accountId) {
        this.withdrawId = withdrawId;
        this.withdrawNo = withdrawNo;
        this.accountId = accountId;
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
