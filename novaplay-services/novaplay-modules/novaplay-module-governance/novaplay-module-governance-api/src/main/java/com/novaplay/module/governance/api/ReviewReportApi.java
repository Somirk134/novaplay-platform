package com.novaplay.module.governance.api;

import com.novaplay.module.governance.api.dto.ReportReviewRequestDTO;
import com.novaplay.module.governance.api.dto.ReportStatusDTO;
import java.util.Optional;

public interface ReviewReportApi {
    Long reportReview(ReportReviewRequestDTO request);
    Optional<ReportStatusDTO> getReportStatus(Long reportId);
}
