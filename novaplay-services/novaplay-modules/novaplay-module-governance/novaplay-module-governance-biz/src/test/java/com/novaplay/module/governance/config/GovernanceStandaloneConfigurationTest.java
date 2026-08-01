package com.novaplay.module.governance.config;

import com.novaplay.module.governance.api.ReportApi;
import com.novaplay.module.governance.api.dto.CreateReportRequest;
import com.novaplay.module.governance.domain.gateway.ReportCacheGateway;
import com.novaplay.module.governance.domain.repository.OutboxRepository;
import com.novaplay.module.governance.domain.repository.ReportRepository;
import com.novaplay.module.governance.infrastructure.api.StandaloneReportApiImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GovernanceStandaloneConfigurationTest {

    private final StandaloneGovernancePersistenceConfiguration config =
            new StandaloneGovernancePersistenceConfiguration();

    @Test
    @DisplayName("standalone no-op persistence beans load")
    void standaloneBeans() {
        ReportRepository reportRepository = config.reportRepository();
        OutboxRepository outboxRepository = config.governanceOutboxRepository();
        ReportCacheGateway cacheGateway = config.reportCacheGateway();
        assertThat(reportRepository).isNotNull();
        assertThat(outboxRepository).isNotNull();
        assertThat(cacheGateway).isNotNull();
    }

    @Test
    @DisplayName("standalone ReportApi no-op")
    void standaloneReportApi() {
        ReportApi reportApi = new StandaloneReportApiImpl();
        CreateReportRequest req = new CreateReportRequest();
        req.setTargetType("POST");
        req.setTargetId(1L);
        assertThat(reportApi.createReport(req).getReportId()).isEqualTo(0L);
        assertThat(reportApi.queryReport(1L)).isEmpty();
    }
}
