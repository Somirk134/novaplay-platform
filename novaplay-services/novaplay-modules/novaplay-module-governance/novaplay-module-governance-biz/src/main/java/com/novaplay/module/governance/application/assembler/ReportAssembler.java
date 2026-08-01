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
