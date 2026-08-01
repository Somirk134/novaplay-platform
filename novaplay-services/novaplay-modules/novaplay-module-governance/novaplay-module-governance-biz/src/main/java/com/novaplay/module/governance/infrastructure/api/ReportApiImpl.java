package com.novaplay.module.governance.infrastructure.api;

import com.novaplay.module.governance.api.ReportApi;
import com.novaplay.module.governance.api.dto.CreateReportRequest;
import com.novaplay.module.governance.api.dto.CreateReportResponse;
import com.novaplay.module.governance.api.dto.ReportDetailDTO;
import com.novaplay.module.governance.api.dto.ReportStatisticsDTO;
import com.novaplay.module.governance.application.command.CancelReportCommand;
import com.novaplay.module.governance.application.command.CreateReportCommand;
import com.novaplay.module.governance.application.query.QueryReportQuery;
import com.novaplay.module.governance.application.query.QueryReportStatisticsQuery;
import com.novaplay.module.governance.application.service.ReportApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class ReportApiImpl implements ReportApi {

    private final ReportApplicationService reportApplicationService;

    @Override
    public CreateReportResponse createReport(CreateReportRequest request) {
        CreateReportCommand cmd = new CreateReportCommand();
        cmd.setTargetType(request.getTargetType());
        cmd.setTargetId(request.getTargetId());
        cmd.setReportType(request.getReportType());
        cmd.setReason(request.getReason());
        cmd.setReporterId(request.getReporterId());
        cmd.setEvidence(request.getEvidence());
        return reportApplicationService.createReport(cmd);
    }

    @Override
    public Optional<ReportDetailDTO> queryReport(Long reportId) {
        QueryReportQuery query = new QueryReportQuery();
        query.setReportId(reportId);
        return reportApplicationService.queryReport(query);
    }

    @Override
    public void cancelReport(Long reportId, Long reporterId) {
        CancelReportCommand cmd = new CancelReportCommand();
        cmd.setReportId(reportId);
        cmd.setReporterId(reporterId);
        reportApplicationService.cancelReport(cmd);
    }

    @Override
    public ReportStatisticsDTO queryReportStatistics(String targetType, Long targetId) {
        QueryReportStatisticsQuery query = new QueryReportStatisticsQuery();
        query.setTargetType(targetType);
        query.setTargetId(targetId);
        return reportApplicationService.queryReportStatistics(query);
    }
}
