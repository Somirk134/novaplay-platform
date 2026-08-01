package com.novaplay.module.governance.domain.model;

import com.novaplay.module.governance.domain.enums.ReportStatus;
import com.novaplay.module.governance.domain.enums.ReportTargetType;
import com.novaplay.module.governance.domain.enums.ReportType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ReviewReportTest {

    @Test
    @DisplayName("create report with evidences")
    void create() {
        ReviewReport report = ReviewReport.create(10L, 1L, ReportType.FRAUD, List.of(100L, 101L));
        assertThat(report.getTargetType()).isEqualTo(ReportTargetType.REVIEW);
        assertThat(report.getTargetId()).isEqualTo(1L);
        assertThat(report.getStatus()).isEqualTo(ReportStatus.PENDING);
        assertThat(report.getEvidences()).hasSize(2);
    }
}
