package com.novaplay.module.operation.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class HomeConfigurationPublishedEvent extends AbstractDomainEvent {
    private final String channel;
    private final Long configId;

    public HomeConfigurationPublishedEvent(String channel, Long configId) {
        this.channel = channel;
        this.configId = configId;
    }

    @Override public String getAggregateId() { return String.valueOf(configId); }
    @Override public String getAggregateType() { return "HomeConfiguration"; }
}
