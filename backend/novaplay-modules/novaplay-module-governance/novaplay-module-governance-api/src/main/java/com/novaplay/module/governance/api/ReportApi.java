package com.novaplay.module.governance.api;

import com.novaplay.module.governance.api.dto.CreateReportRequest;
import com.novaplay.module.governance.api.dto.CreateReportResponse;
import com.novaplay.module.governance.api.dto.ReportDetailDTO;
import com.novaplay.module.governance.api.dto.ReportStatisticsDTO;

import java.util.Optional;

/**
 * Governance Report Published Language — unique cross-context report entry.
 */
public interface ReportApi {

    CreateReportResponse createReport(CreateReportRequest request);

    Optional<ReportDetailDTO> queryReport(Long reportId);

    void cancelReport(Long reportId, Long reporterId);

    ReportStatisticsDTO queryReportStatistics(String targetType, Long targetId);
}
