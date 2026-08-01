package com.novaplay.module.user.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

/**
 * Raised when a real-name apply passes review (实名认证成功事件).
 */
@Getter
public class RealNameApprovedEvent extends AbstractDomainEvent {

    private final Long userId;
    private final Long applyId;

    public RealNameApprovedEvent(Long userId, Long applyId) {
        this.userId = userId;
        this.applyId = applyId;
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
