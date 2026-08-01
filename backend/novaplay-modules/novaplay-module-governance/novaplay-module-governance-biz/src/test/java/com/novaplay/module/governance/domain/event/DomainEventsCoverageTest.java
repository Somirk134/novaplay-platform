package com.novaplay.module.governance.domain.event;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class DomainEventsCoverageTest {
    @Test void allEvents() {
        assertEquals("1", new ReportCreatedEvent(1L, "POST", 2L, 3L, "SPAM").getAggregateId());
        assertEquals("Report", new ReportCreatedEvent(1L, "POST", 2L, 3L, "SPAM").getAggregateType());
        assertEquals("Report", new ReportUpdatedEvent(1L, "IN_REVIEW", 9L).getAggregateType());
        assertEquals("1", new ReportUpdatedEvent(1L, "IN_REVIEW", 9L).getAggregateId());
        assertEquals("Report", new ReportClosedEvent(1L, "ACCEPTED", "ok").getAggregateType());
        assertEquals("1", new ReportClosedEvent(1L, "ACCEPTED", "ok").getAggregateId());
        assertEquals("Review", new ReviewCreatedEvent(1L, 2L, 3L, 4L, "PENDING").getAggregateType());
        assertEquals("1", new ReviewCreatedEvent(1L, 2L, 3L, 4L, "PENDING").getAggregateId());
        assertEquals("Review", new ReviewUpdatedEvent(1L, "APPEND").getAggregateType());
        assertEquals("Review", new ReviewDeletedEvent(1L, "r", 2L).getAggregateType());
        assertEquals("Review", new ReviewApprovedEvent(1L, 2L, BigDecimal.ONE).getAggregateType());
        assertEquals("Review", new ReviewRejectedEvent(1L, "bad").getAggregateType());
        assertEquals("Review", new ReviewLikedEvent(1L, 2L, true, 3).getAggregateType());
        assertEquals("Review", new ReviewRepliedEvent(1L, 2L, "COMPANION", 3L).getAggregateType());
        assertEquals("Review", new ReviewReportedEvent(1L, 2L, 3L, "FRAUD").getAggregateType());
        assertEquals("Review", new ReviewStatisticsChangedEvent("COMPANION", 1L, BigDecimal.ONE, 2L).getAggregateType());
        assertEquals("1", new ReviewStatisticsChangedEvent("COMPANION", 1L, BigDecimal.ONE, 2L).getAggregateId());
    }
}
