package com.novaplay.module.governance.application.service;

import com.novaplay.module.governance.api.dto.CreateReportResponse;
import com.novaplay.module.governance.application.command.CreateReportCommand;
import com.novaplay.module.governance.domain.enums.ReportStatus;
import com.novaplay.module.governance.domain.enums.ReportTargetType;
import com.novaplay.module.governance.domain.enums.ReportType;
import com.novaplay.module.governance.domain.gateway.ReportCacheGateway;
import com.novaplay.module.governance.domain.model.Report;
import com.novaplay.module.governance.domain.repository.ReportRepository;
import com.novaplay.module.governance.domain.service.ReportDomainService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportApplicationServiceTest {

    @Mock private ReportRepository reportRepository;
    @Mock private ReportDomainService reportDomainService;
    @Mock private ReportCacheGateway cacheGateway;
    private final Clock clock = Clock.fixed(Instant.parse("2026-08-01T00:00:00Z"), ZoneId.of("UTC"));

    private ReportApplicationService service() {
        return new ReportApplicationService(reportRepository, reportDomainService, cacheGateway, clock);
    }

    @Test
    @DisplayName("create persists report and outbox")
    void create() {
        when(reportRepository.findActiveByReporterAndTarget(10L, "POST", 1L)).thenReturn(Optional.empty());
        when(reportRepository.save(any(), anyList())).thenAnswer(inv -> {
            Report r = inv.getArgument(0);
            return Report.builder()
                    .id(100L).reporterId(r.getReporterId()).targetType(r.getTargetType())
                    .targetId(r.getTargetId()).reportType(r.getReportType())
                    .status(ReportStatus.PENDING).evidences(r.getEvidences())
                    .createdAt(LocalDateTime.now(clock)).build();
        });
        CreateReportCommand cmd = new CreateReportCommand();
        cmd.setReporterId(10L);
        cmd.setTargetType("POST");
        cmd.setTargetId(1L);
        cmd.setReportType("FRAUD");
        cmd.setEvidence(List.of(1L));
        CreateReportResponse resp = service().createReport(cmd);
        assertThat(resp.getReportId()).isEqualTo(100L);
        verify(reportRepository).saveOutboxEvents(anyList());
        verify(cacheGateway).evictPending("POST", 1L);
    }
}
