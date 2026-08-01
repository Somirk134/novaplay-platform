package com.novaplay.module.governance.domain.factory;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.governance.domain.enums.ReportStatus;
import com.novaplay.module.governance.domain.enums.ReportTargetType;
import com.novaplay.module.governance.domain.model.Report;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReportFactoryTest {

    @Test
    @DisplayName("create report with evidences")
    void create() {
        Report report = ReportFactory.create(10L, "POST", 1L, "FRAUD", "reason",
                List.of(100L, 101L), LocalDateTime.now());
        assertThat(report.getTargetType()).isEqualTo(ReportTargetType.POST);
        assertThat(report.getStatus()).isEqualTo(ReportStatus.PENDING);
        assertThat(report.getEvidences()).hasSize(2);
    }

    @Test
    @DisplayName("reject disabled target type")
    void invalidTargetType() {
        assertThatThrownBy(() -> ReportFactory.create(10L, "USER", 1L, "FRAUD", null,
                null, LocalDateTime.now()))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    @DisplayName("reject invalid report type")
    void invalidReportType() {
        assertThatThrownBy(() -> ReportFactory.create(10L, "POST", 1L, "INVALID", null,
                null, LocalDateTime.now()))
                .isInstanceOf(BusinessException.class);
    }
}
