package com.novaplay.module.governance.application.support;

import com.novaplay.module.governance.domain.enums.ReportStatus;
import com.novaplay.module.governance.domain.enums.ReportTargetType;
import com.novaplay.module.governance.domain.enums.ReportType;
import com.novaplay.module.governance.domain.model.GovOutboxEvent;
import com.novaplay.module.governance.domain.model.Report;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ReportOutboxFactoryTest {

    @Test
    @DisplayName("REVIEW create emits dual outbox events")
    void dualEmitForReview() {
        Report report = Report.builder()
                .id(1L).reporterId(10L).targetType(ReportTargetType.REVIEW).targetId(99L)
                .reportType(ReportType.FRAUD).status(ReportStatus.PENDING).build();
        List<GovOutboxEvent> events = ReportOutboxFactory.forCreated(report, LocalDateTime.now());
        assertThat(events).hasSize(2);
        assertThat(events.stream().map(GovOutboxEvent::getRoutingKey))
                .containsExactlyInAnyOrder("governance.report.created", "governance.review.reported");
    }

    @Test
    @DisplayName("POST create emits single outbox event")
    void singleEmitForPost() {
        Report report = Report.builder()
                .id(2L).reporterId(10L).targetType(ReportTargetType.POST).targetId(50L)
                .reportType(ReportType.HARASSMENT).status(ReportStatus.PENDING).build();
        List<GovOutboxEvent> events = ReportOutboxFactory.forCreated(report, LocalDateTime.now());
        assertThat(events).hasSize(1);
        assertThat(events.get(0).getRoutingKey()).isEqualTo("governance.report.created");
    }

    @Test
    @DisplayName("updated and closed outbox payloads")
    void updatedAndClosed() {
        Report report = Report.builder()
                .id(3L).reporterId(10L).targetType(ReportTargetType.POST).targetId(50L)
                .reportType(ReportType.FRAUD).status(ReportStatus.IN_REVIEW).reason("r").build();
        GovOutboxEvent updated = ReportOutboxFactory.forUpdated(report, 99L, LocalDateTime.now());
        assertThat(updated.getRoutingKey()).isEqualTo("governance.report.updated");
        report = Report.builder()
                .id(3L).reporterId(10L).targetType(ReportTargetType.POST).targetId(50L)
                .reportType(ReportType.FRAUD).status(ReportStatus.CLOSED)
                .result(com.novaplay.module.governance.domain.enums.ReportResult.ACCEPTED)
                .reason("r").build();
        GovOutboxEvent closed = ReportOutboxFactory.forClosed(report, LocalDateTime.now());
        assertThat(closed.getRoutingKey()).isEqualTo("governance.report.closed");
    }
}
