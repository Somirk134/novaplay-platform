package com.novaplay.module.companion.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class CompanionSkillChangedEvent extends AbstractDomainEvent {

    private final Long skillId;
    private final Long companionId;

    public CompanionSkillChangedEvent(Long skillId, Long companionId) {
        this.skillId = skillId;
        this.companionId = companionId;
    }

    @Override
    public String getAggregateId() {
        return String.valueOf(skillId);
    }

    @Override
    public String getAggregateType() {
        return "CompanionSkill";
    }
}
