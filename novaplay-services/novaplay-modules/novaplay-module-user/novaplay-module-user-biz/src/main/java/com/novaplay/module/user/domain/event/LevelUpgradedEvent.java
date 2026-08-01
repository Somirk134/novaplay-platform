package com.novaplay.module.user.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

/**
 * Raised when the growth value crosses a level threshold (等级升级事件).
 */
@Getter
public class LevelUpgradedEvent extends AbstractDomainEvent {

    private final Long userId;
    private final int oldLevel;
    private final int newLevel;
    private final int growthValue;

    public LevelUpgradedEvent(Long userId, int oldLevel, int newLevel, int growthValue) {
        this.userId = userId;
        this.oldLevel = oldLevel;
        this.newLevel = newLevel;
        this.growthValue = growthValue;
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
