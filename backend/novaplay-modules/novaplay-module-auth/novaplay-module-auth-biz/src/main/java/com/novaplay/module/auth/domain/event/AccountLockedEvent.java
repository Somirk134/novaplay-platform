package com.novaplay.module.auth.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

import java.time.Duration;

/**
 * Published when consecutive login failures trigger a temporary lock.
 */
@Getter
public class AccountLockedEvent extends AbstractDomainEvent {

    /** Nullable: lock may target an unknown identifier. */
    private final Long accountId;
    private final String maskedIdentifier;
    private final int failureCount;
    private final Duration lockDuration;

    public AccountLockedEvent(Long accountId, String maskedIdentifier, int failureCount, Duration lockDuration) {
        this.accountId = accountId;
        this.maskedIdentifier = maskedIdentifier;
        this.failureCount = failureCount;
        this.lockDuration = lockDuration;
    }

    @Override
    public String getAggregateId() {
        return accountId == null ? maskedIdentifier : String.valueOf(accountId);
    }

    @Override
    public String getAggregateType() {
        return "AuthAccount";
    }
}
