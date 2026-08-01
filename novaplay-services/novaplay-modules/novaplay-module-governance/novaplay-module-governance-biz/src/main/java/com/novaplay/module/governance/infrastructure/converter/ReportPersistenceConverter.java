package com.novaplay.module.governance.infrastructure.converter;

import com.novaplay.module.governance.domain.enums.GovOutboxStatus;
import com.novaplay.module.governance.domain.enums.ReportResult;
import com.novaplay.module.governance.domain.enums.ReportStatus;
import com.novaplay.module.governance.domain.enums.ReportTargetType;
import com.novaplay.module.governance.domain.enums.ReportType;
import com.novaplay.module.governance.domain.model.Evidence;
import com.novaplay.module.governance.domain.model.GovOutboxEvent;
import com.novaplay.module.governance.domain.model.Report;
import com.novaplay.module.governance.infrastructure.persistence.dataobject.GovOutboxEventDO;
import com.novaplay.module.governance.infrastructure.persistence.dataobject.GovReportDO;
import com.novaplay.module.governance.infrastructure.persistence.dataobject.GovReportEvidenceDO;

import java.util.ArrayList;
import java.util.List;

public final class ReportPersistenceConverter {

    private ReportPersistenceConverter() {
    }

    public static Report toDomain(GovReportDO d, List<GovReportEvidenceDO> evidences) {
        List<Evidence> evidenceList = evidences == null ? new ArrayList<>() : evidences.stream()
                .map(e -> Evidence.builder()
                        .id(e.getId())
                        .reportId(e.getReportId())
                        .ossFileId(e.getOssFileId())
                        .sortOrder(e.getSortOrder() == null ? 0 : e.getSortOrder())
                        .build())
                .toList();
        return Report.builder()
                .id(d.getId())
                .reporterId(d.getReporterId())
                .targetType(ReportTargetType.valueOf(d.getTargetType()))
                .targetId(d.getTargetId())
                .reportType(ReportType.valueOf(d.getReportType()))
                .reason(d.getReason())
                .status(ReportStatus.valueOf(d.getStatus()))
                .result(d.getResult() == null ? null : ReportResult.valueOf(d.getResult()))
                .closedAt(d.getClosedAt())
                .operatorId(d.getOperatorId())
                .createdAt(d.getCreateTime())
                .updatedAt(d.getUpdateTime())
                .evidences(new ArrayList<>(evidenceList))
                .build();
    }

    public static GovReportDO toDO(Report report) {
        GovReportDO d = new GovReportDO();
        if (report.getId() != null) {
            d.setId(report.getId());
        }
        d.setReporterId(report.getReporterId());
        d.setTargetType(report.getTargetType().name());
        d.setTargetId(report.getTargetId());
        d.setReportType(report.getReportType().name());
        d.setReason(report.getReason());
        d.setStatus(report.getStatus().name());
        d.setResult(report.getResult() == null ? null : report.getResult().name());
        d.setClosedAt(report.getClosedAt());
        d.setOperatorId(report.getOperatorId());
        return d;
    }

    public static GovReportEvidenceDO toEvidenceDO(Evidence e, Long reportId) {
        GovReportEvidenceDO d = new GovReportEvidenceDO();
        d.setReportId(reportId);
        d.setOssFileId(e.getOssFileId());
        d.setSortOrder(e.getSortOrder());
        return d;
    }

    public static GovOutboxEvent toOutbox(GovOutboxEventDO d) {
        return GovOutboxEvent.builder()
                .id(d.getId())
                .eventId(d.getEventId())
                .eventType(d.getEventType())
                .routingKey(d.getRoutingKey())
                .payloadJson(d.getPayloadJson())
                .aggregateType(d.getAggregateType())
                .aggregateId(d.getAggregateId())
                .status(GovOutboxStatus.from(d.getStatus()))
                .retryCount(d.getRetryCount() == null ? 0 : d.getRetryCount())
                .nextRetryAt(d.getNextRetryAt())
                .sentAt(d.getSentAt())
                .lastError(d.getLastError())
                .build();
    }

    public static GovOutboxEventDO toOutboxDO(GovOutboxEvent event) {
        GovOutboxEventDO d = new GovOutboxEventDO();
        if (event.getId() != null) {
            d.setId(event.getId());
        }
        d.setEventId(event.getEventId());
        d.setEventType(event.getEventType());
        d.setRoutingKey(event.getRoutingKey());
        d.setPayloadJson(event.getPayloadJson());
        d.setAggregateType(event.getAggregateType());
        d.setAggregateId(event.getAggregateId());
        d.setStatus(event.getStatus().name());
        d.setRetryCount(event.getRetryCount());
        d.setNextRetryAt(event.getNextRetryAt());
        d.setSentAt(event.getSentAt());
        d.setLastError(event.getLastError());
        return d;
    }
}
