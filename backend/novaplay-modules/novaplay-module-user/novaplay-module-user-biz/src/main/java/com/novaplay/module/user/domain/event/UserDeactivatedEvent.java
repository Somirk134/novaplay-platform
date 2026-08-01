package com.novaplay.module.user.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

/**
 * Raised when the deactivation cooling period ends and the account is
 * finally closed (注销事件).
 */
@Getter
public class UserDeactivatedEvent extends AbstractDomainEvent {

    private final Long userId;
    private final Long accountId;

    public UserDeactivatedEvent(Long userId, Long accountId) {
        this.userId = userId;
        this.accountId = accountId;
    }

    @Override
    public String getAggregateId() {
        return String.valueOf(userId);
    }

    @Override
    public String getAggregateType() {
        return "User";
    }
}
