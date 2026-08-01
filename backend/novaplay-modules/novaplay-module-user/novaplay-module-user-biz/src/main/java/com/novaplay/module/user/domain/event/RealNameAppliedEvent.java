package com.novaplay.module.user.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

/**
 * Raised when a real-name verification apply is submitted (实名认证申请事件).
 */
@Getter
public class RealNameAppliedEvent extends AbstractDomainEvent {

    private final Long userId;
    private final Long applyId;

    public RealNameAppliedEvent(Long userId, Long applyId) {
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
