package com.novaplay.module.user.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

/**
 * Raised after a follow relation is removed (取消关注事件).
 */
@Getter
public class UserUnfollowedEvent extends AbstractDomainEvent {

    private final Long userId;
    private final Long targetUserId;

    public UserUnfollowedEvent(Long userId, Long targetUserId) {
        this.userId = userId;
        this.targetUserId = targetUserId;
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
