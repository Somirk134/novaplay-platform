package com.novaplay.module.operation.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class AnnouncementDeletedEvent extends AbstractDomainEvent {
    private final Long announcementId;

    public AnnouncementDeletedEvent(Long announcementId) {
        this.announcementId = announcementId;
    }

    @Override public String getAggregateId() { return String.valueOf(announcementId); }
    @Override public String getAggregateType() { return "Announcement"; }
}
