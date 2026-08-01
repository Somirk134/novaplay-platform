package com.novaplay.module.governance.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class ReportClosedEvent extends AbstractDomainEvent {
    private final Long reportId;
    private final String result;
    private final String reason;

    public ReportClosedEvent(Long reportId, String result, String reason) {
        this.reportId = reportId;
        this.result = result;
        this.reason = reason;
    }

    @Override public String getAggregateId() { return String.valueOf(reportId); }
    @Override public String getAggregateType() { return "Report"; }
}
