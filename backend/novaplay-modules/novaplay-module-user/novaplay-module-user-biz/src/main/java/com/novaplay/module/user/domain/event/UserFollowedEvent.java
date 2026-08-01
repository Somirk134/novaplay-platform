package com.novaplay.module.user.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

/**
 * Raised after a follow relation is established (关注事件).
 */
@Getter
public class UserFollowedEvent extends AbstractDomainEvent {

    private final Long userId;
    private final Long targetUserId;
    private final boolean mutual;

    public UserFollowedEvent(Long userId, Long targetUserId, boolean mutual) {
        this.userId = userId;
        this.targetUserId = targetUserId;
        this.mutual = mutual;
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
