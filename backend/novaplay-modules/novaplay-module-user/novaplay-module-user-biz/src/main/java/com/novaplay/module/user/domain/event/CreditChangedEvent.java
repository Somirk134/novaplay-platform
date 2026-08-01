package com.novaplay.module.user.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import com.novaplay.module.user.domain.enums.CreditChangeType;
import lombok.Getter;

/**
 * Raised on every credit score mutation - gain, deduction, freeze or
 * restore (信用变更事件).
 */
@Getter
public class CreditChangedEvent extends AbstractDomainEvent {

    private final Long userId;
    private final CreditChangeType changeType;
    private final int beforeScore;
    private final int afterScore;
    private final String reason;

    public CreditChangedEvent(Long userId, CreditChangeType changeType,
                              int beforeScore, int afterScore, String reason) {
        this.userId = userId;
        this.changeType = changeType;
        this.beforeScore = beforeScore;
        this.afterScore = afterScore;
        this.reason = reason;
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
