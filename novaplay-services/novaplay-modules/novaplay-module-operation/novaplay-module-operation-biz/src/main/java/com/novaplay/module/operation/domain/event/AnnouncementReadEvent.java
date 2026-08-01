package com.novaplay.module.operation.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class AnnouncementReadEvent extends AbstractDomainEvent {
    private final Long announcementId;
    private final Long userId;

    public AnnouncementReadEvent(Long announcementId, Long userId) {
        this.announcementId = announcementId;
        this.userId = userId;
    }

    @Override public String getAggregateId() { return String.valueOf(announcementId); }
    @Override public String getAggregateType() { return "Announcement"; }
}
