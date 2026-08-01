package com.novaplay.module.governance.infrastructure.api;

import com.novaplay.module.governance.api.ReviewReportApi;
import com.novaplay.module.governance.api.dto.ReportReviewRequestDTO;
import com.novaplay.module.governance.api.dto.ReportStatusDTO;
import com.novaplay.module.governance.application.command.ReportReviewCommand;
import com.novaplay.module.governance.application.service.ReviewApplicationService;
import com.novaplay.module.governance.domain.model.ReviewReport;
import com.novaplay.module.governance.domain.repository.ReviewReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReviewReportApiImpl implements ReviewReportApi {

    private final ReviewApplicationService applicationService;
    private final ReviewReportRepository reportRepository;

    @Override
    public Long reportReview(ReportReviewRequestDTO request) {
        ReportReviewCommand cmd = new ReportReviewCommand();
        cmd.setReviewId(request.getReviewId());
        cmd.setReporterId(request.getReporterId());
        cmd.setReportType(request.getReportType());
        cmd.setEvidenceOssFileIds(request.getEvidenceOssFileIds());
        return applicationService.report(cmd);
    }

    @Override
    public Optional<ReportStatusDTO> getReportStatus(Long reportId) {
        return reportRepository.findById(reportId).map(this::toDto);
    }

    private ReportStatusDTO toDto(ReviewReport report) {
        ReportStatusDTO dto = new ReportStatusDTO();
        dto.setReportId(report.getId());
        dto.setReviewId(report.getTargetId());
        dto.setReportType(report.getReportType().name());
        dto.setStatus(report.getStatus().name());
        return dto;
    }
}
