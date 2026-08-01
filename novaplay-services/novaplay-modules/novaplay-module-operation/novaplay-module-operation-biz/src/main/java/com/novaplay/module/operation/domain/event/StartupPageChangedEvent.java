package com.novaplay.module.operation.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class StartupPageChangedEvent extends AbstractDomainEvent {
    private final String platform;
    private final Long startupPageId;

    public StartupPageChangedEvent(String platform, Long startupPageId) {
        this.platform = platform;
        this.startupPageId = startupPageId;
    }

    @Override public String getAggregateId() { return String.valueOf(startupPageId); }
    @Override public String getAggregateType() { return "StartupPage"; }
}
