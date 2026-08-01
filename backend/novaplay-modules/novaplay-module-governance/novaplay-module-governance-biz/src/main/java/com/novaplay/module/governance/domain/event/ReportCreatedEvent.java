package com.novaplay.module.governance.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class ReportCreatedEvent extends AbstractDomainEvent {
    private final Long reportId;
    private final String targetType;
    private final Long targetId;
    private final Long reporterId;
    private final String reportType;

    public ReportCreatedEvent(Long reportId, String targetType, Long targetId,
                              Long reporterId, String reportType) {
        this.reportId = reportId;
        this.targetType = targetType;
        this.targetId = targetId;
        this.reporterId = reporterId;
        this.reportType = reportType;
    }

    @Override public String getAggregateId() { return String.valueOf(reportId); }
    @Override public String getAggregateType() { return "Report"; }
}
