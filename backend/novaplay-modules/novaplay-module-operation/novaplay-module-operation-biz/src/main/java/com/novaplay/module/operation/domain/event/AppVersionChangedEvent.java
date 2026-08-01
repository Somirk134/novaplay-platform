package com.novaplay.module.operation.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class AppVersionChangedEvent extends AbstractDomainEvent {
    private final String platform;
    private final Long versionId;

    public AppVersionChangedEvent(String platform, Long versionId) {
        this.platform = platform;
        this.versionId = versionId;
    }

    @Override public String getAggregateId() { return String.valueOf(versionId); }
    @Override public String getAggregateType() { return "AppVersion"; }
}
