package com.novaplay.module.governance.infrastructure.api;

import com.novaplay.module.governance.api.ReportApi;
import com.novaplay.module.governance.api.ReviewReportApi;
import com.novaplay.module.governance.api.dto.CreateReportRequest;
import com.novaplay.module.governance.api.dto.CreateReportResponse;
import com.novaplay.module.governance.api.dto.ReportReviewRequestDTO;
import com.novaplay.module.governance.api.dto.ReportStatusDTO;
import com.novaplay.module.governance.domain.enums.ReportTargetType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ReviewReportApiImpl implements ReviewReportApi {

    private final ReportApi reportApi;

    @Override
    public Long reportReview(ReportReviewRequestDTO request) {
        CreateReportRequest createRequest = new CreateReportRequest();
        createRequest.setTargetType(ReportTargetType.REVIEW.name());
        createRequest.setTargetId(request.getReviewId());
        createRequest.setReporterId(request.getReporterId());
        createRequest.setReportType(request.getReportType());
        createRequest.setEvidence(request.getEvidenceOssFileIds());
        CreateReportResponse response = reportApi.createReport(createRequest);
        return response.getReportId();
    }

    @Override
    public Optional<ReportStatusDTO> getReportStatus(Long reportId) {
        return reportApi.queryReport(reportId).map(detail -> {
            ReportStatusDTO dto = new ReportStatusDTO();
            dto.setReportId(detail.getReportId());
            dto.setReviewId(detail.getTargetId());
            dto.setReportType(detail.getReportType());
            dto.setStatus(detail.getStatus());
            return dto;
        });
    }
}
