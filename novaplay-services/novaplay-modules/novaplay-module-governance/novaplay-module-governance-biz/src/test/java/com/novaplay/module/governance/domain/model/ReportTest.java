package com.novaplay.module.governance.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.governance.domain.enums.ReportResult;
import com.novaplay.module.governance.domain.enums.ReportStatus;
import com.novaplay.module.governance.domain.enums.ReportTargetType;
import com.novaplay.module.governance.domain.enums.ReportType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReportTest {

    private Report pendingReport() {
        return Report.builder()
                .id(1L).reporterId(10L)
                .targetType(ReportTargetType.POST).targetId(100L)
                .reportType(ReportType.FRAUD).status(ReportStatus.PENDING)
                .evidences(List.of(Evidence.builder().ossFileId(1L).sortOrder(0).build()))
                .createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("cancel from PENDING sets CLOSED/CANCELLED")
    void cancelPending() {
        Report report = pendingReport();
        LocalDateTime now = LocalDateTime.now();
        report.cancel(10L, now);
        assertThat(report.getStatus()).isEqualTo(ReportStatus.CLOSED);
        assertThat(report.getResult()).isEqualTo(ReportResult.CANCELLED);
        assertThat(report.getClosedAt()).isEqualTo(now);
    }

    @Test
    @DisplayName("cancel is idempotent when already CANCELLED")
    void cancelIdempotent() {
        Report report = pendingReport();
        report.cancel(10L, LocalDateTime.now());
        report.cancel(10L, LocalDateTime.now());
        assertThat(report.getResult()).isEqualTo(ReportResult.CANCELLED);
    }

    @Test
    @DisplayName("cancel forbidden for non-owner")
    void cancelForbidden() {
        Report report = pendingReport();
        assertThatThrownBy(() -> report.cancel(99L, LocalDateTime.now()))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    @DisplayName("isActive returns true for PENDING and IN_REVIEW")
    void isActive() {
        Report report = pendingReport();
        assertThat(report.isActive()).isTrue();
        report.moveToInReview(LocalDateTime.now());
        assertThat(report.isActive()).isTrue();
    }
}
