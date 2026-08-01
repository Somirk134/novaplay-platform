package com.novaplay.module.social.infrastructure.gateway;

import com.novaplay.module.governance.api.ReportApi;
import com.novaplay.module.governance.api.dto.CreateReportRequest;
import com.novaplay.module.governance.api.dto.CreateReportResponse;
import com.novaplay.module.social.domain.gateway.GovernanceReportGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Profile("!standalone")
@RequiredArgsConstructor
public class GovernanceReportGatewayImpl implements GovernanceReportGateway {

    private final ReportApi reportApi;

    @Override
    public Long report(String targetType, Long targetId, Long reporterId,
                       String reportType, List<Long> evidenceOssFileIds) {
        CreateReportRequest request = new CreateReportRequest();
        request.setTargetType(targetType);
        request.setTargetId(targetId);
        request.setReporterId(reporterId);
        request.setReportType(reportType);
        request.setEvidence(evidenceOssFileIds);
        CreateReportResponse response = reportApi.createReport(request);
        return response.getReportId();
    }
}
