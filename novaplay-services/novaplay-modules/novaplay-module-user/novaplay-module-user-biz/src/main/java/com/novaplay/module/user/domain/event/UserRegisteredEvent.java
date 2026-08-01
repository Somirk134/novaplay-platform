package com.novaplay.module.user.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

/**
 * Raised when a user profile is created for a registered account.
 */
@Getter
public class UserRegisteredEvent extends AbstractDomainEvent {

    private final Long userId;
    private final Long accountId;
    private final String userNo;
    private final String nickname;

    public UserRegisteredEvent(Long userId, Long accountId, String userNo, String nickname) {
        this.userId = userId;
        this.accountId = accountId;
        this.userNo = userNo;
        this.nickname = nickname;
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
