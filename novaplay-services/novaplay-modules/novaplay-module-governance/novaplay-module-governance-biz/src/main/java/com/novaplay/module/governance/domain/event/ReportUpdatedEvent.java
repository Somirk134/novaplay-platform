package com.novaplay.module.governance.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class ReportUpdatedEvent extends AbstractDomainEvent {
    private final Long reportId;
    private final String status;
    private final Long operatorId;

    public ReportUpdatedEvent(Long reportId, String status, Long operatorId) {
        this.reportId = reportId;
        this.status = status;
        this.operatorId = operatorId;
    }

    @Override public String getAggregateId() { return String.valueOf(reportId); }
    @Override public String getAggregateType() { return "Report"; }
}
