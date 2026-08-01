package com.novaplay.module.operation.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class AnnouncementPublishedEvent extends AbstractDomainEvent {
    private final Long announcementId;
    private final String category;

    public AnnouncementPublishedEvent(Long announcementId, String category) {
        this.announcementId = announcementId;
        this.category = category;
    }

    @Override public String getAggregateId() { return String.valueOf(announcementId); }
    @Override public String getAggregateType() { return "Announcement"; }
}
