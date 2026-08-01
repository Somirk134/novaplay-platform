package com.novaplay.module.governance.infrastructure.api;

import com.novaplay.module.governance.api.ReportApi;
import com.novaplay.module.governance.api.dto.CreateReportRequest;
import com.novaplay.module.governance.api.dto.CreateReportResponse;
import com.novaplay.module.governance.api.dto.ReportDetailDTO;
import com.novaplay.module.governance.api.dto.ReportStatisticsDTO;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@Profile("standalone")
public class StandaloneReportApiImpl implements ReportApi {

    @Override
    public CreateReportResponse createReport(CreateReportRequest request) {
        CreateReportResponse resp = new CreateReportResponse();
        resp.setReportId(0L);
        resp.setStatus("PENDING");
        resp.setTargetType(request.getTargetType());
        resp.setTargetId(request.getTargetId());
        resp.setCreatedAt(LocalDateTime.now());
        return resp;
    }

    @Override
    public Optional<ReportDetailDTO> queryReport(Long reportId) {
        return Optional.empty();
    }

    @Override
    public void cancelReport(Long reportId, Long reporterId) {
        // no-op for standalone
    }

    @Override
    public ReportStatisticsDTO queryReportStatistics(String targetType, Long targetId) {
        ReportStatisticsDTO dto = new ReportStatisticsDTO();
        dto.setTargetType(targetType);
        dto.setTargetId(targetId);
        return dto;
    }
}
