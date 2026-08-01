package com.novaplay.module.user.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

/**
 * Raised when a real-name apply is rejected.
 */
@Getter
public class RealNameRejectedEvent extends AbstractDomainEvent {

    private final Long userId;
    private final Long applyId;
    private final String rejectReason;

    public RealNameRejectedEvent(Long userId, Long applyId, String rejectReason) {
        this.userId = userId;
        this.applyId = applyId;
        this.rejectReason = rejectReason;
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
