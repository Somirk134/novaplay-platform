package com.novaplay.module.governance.domain.repository;

import com.novaplay.module.governance.domain.model.GovOutboxEvent;
import com.novaplay.module.governance.domain.model.Report;

import java.util.List;
import java.util.Optional;

public interface ReportRepository {
    Report save(Report report, List<GovOutboxEvent> outboxEvents);
    void saveOutboxEvents(List<GovOutboxEvent> outboxEvents);
    Report update(Report report, List<GovOutboxEvent> outboxEvents);
    Optional<Report> findById(Long reportId);
    Optional<Report> findByReporterAndTarget(Long reporterId, String targetType, Long targetId);
    Optional<Report> findActiveByReporterAndTarget(Long reporterId, String targetType, Long targetId);
    void softDelete(Long reportId);
    ReportTargetStatistics countByTarget(String targetType, Long targetId);

    record ReportTargetStatistics(long pendingCount, long inReviewCount, long closedCount,
                                  long acceptedCount, java.time.LocalDateTime lastReportedAt) {}
}
