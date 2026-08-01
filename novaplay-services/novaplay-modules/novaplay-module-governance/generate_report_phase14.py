#!/usr/bin/env python3
"""Phase 14.2 Governance Report code generator."""
import os

BASE = os.path.join(os.path.dirname(__file__), "novaplay-module-governance-biz", "src", "main", "java", "com", "novaplay", "module", "governance")
TEST = os.path.join(os.path.dirname(__file__), "novaplay-module-governance-biz", "src", "test", "java", "com", "novaplay", "module", "governance")

def write(rel_path, content, test=False):
    root = TEST if test else BASE
    path = os.path.join(root, rel_path.replace("/", os.sep))
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        f.write(content.strip() + "\n")
    print(f"Wrote {path}")

FILES = {}

FILES["domain/model/Report.java"] = '''
package com.novaplay.module.governance.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.governance.domain.enums.ReportErrorCode;
import com.novaplay.module.governance.domain.enums.ReportResult;
import com.novaplay.module.governance.domain.enums.ReportStatus;
import com.novaplay.module.governance.domain.enums.ReportTargetType;
import com.novaplay.module.governance.domain.enums.ReportType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Report {
    @Builder.Default
    private List<Evidence> evidences = new ArrayList<>();
    private Long id;
    private Long reporterId;
    private ReportTargetType targetType;
    private Long targetId;
    private ReportType reportType;
    private String reason;
    private ReportStatus status;
    private ReportResult result;
    private LocalDateTime closedAt;
    private Long operatorId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public void assignId(Long id) {
        this.id = id;
    }

    public void cancel(Long reporterId, LocalDateTime now) {
        if (status == ReportStatus.CLOSED && result == ReportResult.CANCELLED) {
            return;
        }
        if (status != ReportStatus.PENDING || !Objects.equals(this.reporterId, reporterId)) {
            throw new BusinessException(ReportErrorCode.GOV_REPORT_CANCEL_FORBIDDEN);
        }
        status = ReportStatus.CLOSED;
        result = ReportResult.CANCELLED;
        closedAt = now;
        updatedAt = now;
    }

    public void moveToInReview(LocalDateTime now) {
        if (status != ReportStatus.PENDING) {
            throw new BusinessException(ReportErrorCode.GOV_REPORT_STATUS_INVALID);
        }
        status = ReportStatus.IN_REVIEW;
        updatedAt = now;
    }

    public void close(ReportResult closeResult, Long operatorId, LocalDateTime now) {
        if (status == ReportStatus.CLOSED) {
            throw new BusinessException(ReportErrorCode.GOV_REPORT_STATUS_INVALID);
        }
        if (closeResult == ReportResult.CANCELLED) {
            throw new BusinessException(ReportErrorCode.GOV_REPORT_STATUS_INVALID);
        }
        status = ReportStatus.CLOSED;
        result = closeResult;
        this.operatorId = operatorId;
        closedAt = now;
        updatedAt = now;
    }

    public boolean isActive() {
        return status == ReportStatus.PENDING || status == ReportStatus.IN_REVIEW;
    }

    public List<Long> evidenceFileIds() {
        return evidences.stream().map(Evidence::getOssFileId).toList();
    }
}
'''

FILES["domain/factory/ReportFactory.java"] = '''
package com.novaplay.module.governance.domain.factory;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.governance.domain.enums.ReportErrorCode;
import com.novaplay.module.governance.domain.enums.ReportStatus;
import com.novaplay.module.governance.domain.enums.ReportTargetType;
import com.novaplay.module.governance.domain.enums.ReportType;
import com.novaplay.module.governance.domain.model.Evidence;
import com.novaplay.module.governance.domain.model.Report;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class ReportFactory {

    private ReportFactory() {
    }

    public static Report create(Long reporterId, String targetType, Long targetId,
                                String reportType, String reason, List<Long> evidenceFileIds,
                                LocalDateTime now) {
        ReportTargetType type = resolveTargetType(targetType);
        ReportType rType = resolveReportType(reportType);
        List<Evidence> evidences = new ArrayList<>();
        if (evidenceFileIds != null) {
            int order = 0;
            for (Long fileId : evidenceFileIds) {
                evidences.add(Evidence.builder().ossFileId(fileId).sortOrder(order++).build());
            }
        }
        return Report.builder()
                .reporterId(reporterId)
                .targetType(type)
                .targetId(targetId)
                .reportType(rType)
                .reason(reason)
                .status(ReportStatus.PENDING)
                .evidences(evidences)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    private static ReportTargetType resolveTargetType(String targetType) {
        try {
            ReportTargetType type = ReportTargetType.from(targetType);
            if (!type.isEnabled()) {
                throw new BusinessException(ReportErrorCode.GOV_REPORT_TARGET_TYPE_INVALID);
            }
            return type;
        } catch (IllegalArgumentException ex) {
            throw new BusinessException(ReportErrorCode.GOV_REPORT_TARGET_TYPE_INVALID);
        }
    }

    private static ReportType resolveReportType(String reportType) {
        try {
            return ReportType.from(reportType);
        } catch (IllegalArgumentException ex) {
            throw new BusinessException(ReportErrorCode.GOV_REPORT_TYPE_INVALID);
        }
    }
}
'''

FILES["domain/specification/ReportSpecification.java"] = '''
package com.novaplay.module.governance.domain.specification;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.governance.domain.enums.ReportErrorCode;
import com.novaplay.module.governance.domain.model.Report;

import java.util.Optional;

public final class ReportSpecification {

    private ReportSpecification() {
    }

    public static void assertNoActiveReport(Optional<Report> existing) {
        if (existing.isPresent() && existing.get().isActive()) {
            throw new BusinessException(ReportErrorCode.GOV_REPORT_DUPLICATE);
        }
    }

    public static boolean canCancel(Report report, Long reporterId) {
        return report.getStatus().name().equals("PENDING")
                && report.getReporterId().equals(reporterId);
    }
}
'''

FILES["domain/service/ReportDomainService.java"] = '''
package com.novaplay.module.governance.domain.service;

import com.novaplay.module.governance.domain.model.Report;
import com.novaplay.module.governance.domain.repository.ReportRepository;

import java.util.Optional;

public class ReportDomainService {

    private final ReportRepository reportRepository;

    public ReportDomainService(ReportRepository reportRepository) {
        this.reportRepository = reportRepository;
    }

    public void archiveClosedIfPresent(Long reporterId, String targetType, Long targetId) {
        Optional<Report> existing = reportRepository.findByReporterAndTarget(reporterId, targetType, targetId);
        if (existing.isPresent() && !existing.get().isActive()) {
            reportRepository.softDelete(existing.get().getId());
        }
    }
}
'''

FILES["domain/repository/ReportRepository.java"] = '''
package com.novaplay.module.governance.domain.repository;

import com.novaplay.module.governance.domain.model.GovOutboxEvent;
import com.novaplay.module.governance.domain.model.Report;

import java.util.List;
import java.util.Optional;

public interface ReportRepository {
    Report save(Report report, List<GovOutboxEvent> outboxEvents);
    Report update(Report report, List<GovOutboxEvent> outboxEvents);
    Optional<Report> findById(Long reportId);
    Optional<Report> findByReporterAndTarget(Long reporterId, String targetType, Long targetId);
    Optional<Report> findActiveByReporterAndTarget(Long reporterId, String targetType, Long targetId);
    void softDelete(Long reportId);
    ReportTargetStatistics countByTarget(String targetType, Long targetId);

    record ReportTargetStatistics(long pendingCount, long inReviewCount, long closedCount,
                                  long acceptedCount, java.time.LocalDateTime lastReportedAt) {}
}
'''

FILES["domain/repository/OutboxRepository.java"] = '''
package com.novaplay.module.governance.domain.repository;

import com.novaplay.module.governance.domain.model.GovOutboxEvent;

import java.time.LocalDateTime;
import java.util.List;

public interface OutboxRepository {
    GovOutboxEvent save(GovOutboxEvent event);
    void update(GovOutboxEvent event);
    List<GovOutboxEvent> findPending(LocalDateTime before, int limit);
}
'''

FILES["domain/model/GovOutboxEvent.java"] = '''
package com.novaplay.module.governance.domain.model;

import com.novaplay.module.governance.domain.enums.GovOutboxStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class GovOutboxEvent {
    private Long id;
    private String eventId;
    private String eventType;
    private String routingKey;
    private String payloadJson;
    private String aggregateType;
    private Long aggregateId;
    private GovOutboxStatus status;
    private int retryCount;
    private LocalDateTime nextRetryAt;
    private LocalDateTime sentAt;
    private String lastError;

    public void markSent(LocalDateTime now) {
        status = GovOutboxStatus.SENT;
        sentAt = now;
        lastError = null;
    }

    public void markRetry(String message, LocalDateTime nextRetry) {
        retryCount++;
        lastError = message;
        nextRetryAt = nextRetry;
        if (retryCount >= 3) {
            status = GovOutboxStatus.DEAD;
        } else {
            status = GovOutboxStatus.PENDING;
        }
    }
}
'''

FILES["domain/event/ReportCreatedEvent.java"] = '''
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
'''

FILES["domain/event/ReportUpdatedEvent.java"] = '''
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
'''

FILES["domain/event/ReportClosedEvent.java"] = '''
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
'''

FILES["domain/gateway/ReportCacheGateway.java"] = '''
package com.novaplay.module.governance.domain.gateway;

import com.novaplay.module.governance.api.dto.ReportDetailDTO;

import java.util.Optional;

public interface ReportCacheGateway {
    void evictDetail(Long reportId);
    void evictPending(String targetType, Long targetId);
    void evictReviewPending(Long reviewId);
    void putDetail(ReportDetailDTO detail);
    Optional<ReportDetailDTO> getDetail(Long reportId);
}
'''

FILES["application/command/CreateReportCommand.java"] = '''
package com.novaplay.module.governance.application.command;

import lombok.Data;
import java.util.List;

@Data
public class CreateReportCommand {
    private String targetType;
    private Long targetId;
    private String reportType;
    private String reason;
    private Long reporterId;
    private List<Long> evidence;
}
'''

FILES["application/command/CancelReportCommand.java"] = '''
package com.novaplay.module.governance.application.command;

import lombok.Data;

@Data
public class CancelReportCommand {
    private Long reportId;
    private Long reporterId;
}
'''

FILES["application/assembler/ReportAssembler.java"] = '''
package com.novaplay.module.governance.application.assembler;

import com.novaplay.module.governance.api.dto.CreateReportResponse;
import com.novaplay.module.governance.api.dto.ReportDetailDTO;
import com.novaplay.module.governance.api.dto.ReportStatisticsDTO;
import com.novaplay.module.governance.domain.model.Report;
import com.novaplay.module.governance.domain.repository.ReportRepository;

public final class ReportAssembler {

    private ReportAssembler() {
    }

    public static CreateReportResponse toCreateResponse(Report report) {
        CreateReportResponse resp = new CreateReportResponse();
        resp.setReportId(report.getId());
        resp.setStatus(report.getStatus().name());
        resp.setTargetType(report.getTargetType().name());
        resp.setTargetId(report.getTargetId());
        resp.setCreatedAt(report.getCreatedAt());
        return resp;
    }

    public static ReportDetailDTO toDetail(Report report) {
        ReportDetailDTO dto = new ReportDetailDTO();
        dto.setReportId(report.getId());
        dto.setTargetType(report.getTargetType().name());
        dto.setTargetId(report.getTargetId());
        dto.setReportType(report.getReportType().name());
        dto.setReason(report.getReason());
        dto.setReporterId(report.getReporterId());
        dto.setEvidence(report.evidenceFileIds());
        dto.setStatus(report.getStatus().name());
        dto.setResult(report.getResult() == null ? null : report.getResult().name());
        dto.setCreatedAt(report.getCreatedAt());
        dto.setUpdatedAt(report.getUpdatedAt());
        dto.setClosedAt(report.getClosedAt());
        return dto;
    }

    public static ReportStatisticsDTO toStatistics(String targetType, Long targetId,
                                                    ReportRepository.ReportTargetStatistics stats) {
        ReportStatisticsDTO dto = new ReportStatisticsDTO();
        dto.setTargetType(targetType);
        dto.setTargetId(targetId);
        dto.setPendingCount(stats.pendingCount());
        dto.setInReviewCount(stats.inReviewCount());
        dto.setClosedCount(stats.closedCount());
        dto.setAcceptedCount(stats.acceptedCount());
        dto.setLastReportedAt(stats.lastReportedAt());
        return dto;
    }
}
'''

if __name__ == "__main__":
    for rel, content in FILES.items():
        write(rel, content)
    print(f"Generated {len(FILES)} files (batch 1)")
