package com.novaplay.module.governance.domain.service;

import com.novaplay.module.governance.domain.enums.ReportStatus;
import com.novaplay.module.governance.domain.enums.ReportTargetType;
import com.novaplay.module.governance.domain.enums.ReportType;
import com.novaplay.module.governance.domain.model.Report;
import com.novaplay.module.governance.domain.repository.ReportRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReportDomainServiceTest {

    @Mock private ReportRepository reportRepository;

    @Test
    @DisplayName("archive closed report before re-report")
    void archiveClosed() {
        Report closed = Report.builder()
                .id(5L).reporterId(1L).targetType(ReportTargetType.REVIEW).targetId(2L)
                .reportType(ReportType.FRAUD).status(ReportStatus.CLOSED).build();
        when(reportRepository.findByReporterAndTarget(1L, "REVIEW", 2L)).thenReturn(Optional.of(closed));
        new ReportDomainService(reportRepository).archiveClosedIfPresent(1L, "REVIEW", 2L);
        verify(reportRepository).softDelete(5L);
    }
}
