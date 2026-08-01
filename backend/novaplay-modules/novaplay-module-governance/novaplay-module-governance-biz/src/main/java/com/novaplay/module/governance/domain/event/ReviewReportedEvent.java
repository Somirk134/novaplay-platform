package com.novaplay.module.governance.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class ReviewReportedEvent extends AbstractDomainEvent {
    private final Long reviewId;
    private final Long reportId;
    private final Long reporterId;
    private final String reportType;
    public ReviewReportedEvent(Long reviewId, Long reportId, Long reporterId, String reportType) {
        this.reviewId = reviewId;
        this.reportId = reportId;
        this.reporterId = reporterId;
        this.reportType = reportType;
    }

    @Override public String getAggregateId() { return String.valueOf(reviewId); }
    @Override public String getAggregateType() { return "Review"; }
}
