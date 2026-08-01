package com.novaplay.module.social.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class TopicChangedDomainEvent extends AbstractDomainEvent {
    private final Long topicId;
    private final String status;
    private final boolean hotFlag;

    public TopicChangedDomainEvent(Long topicId, String status, boolean hotFlag) {
        this.topicId = topicId;
        this.status = status;
        this.hotFlag = hotFlag;
    }

    @Override public String getAggregateId() { return String.valueOf(topicId); }
    @Override public String getAggregateType() { return "Topic"; }
}
