package com.novaplay.module.governance.domain.specification;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.governance.domain.enums.ReportStatus;
import com.novaplay.module.governance.domain.enums.ReportTargetType;
import com.novaplay.module.governance.domain.enums.ReportType;
import com.novaplay.module.governance.domain.model.Report;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReportSpecificationTest {

    @Test
    @DisplayName("reject duplicate active report")
    void duplicateActive() {
        Report active = Report.builder()
                .reporterId(1L).targetType(ReportTargetType.REVIEW).targetId(2L)
                .reportType(ReportType.FRAUD).status(ReportStatus.PENDING).build();
        assertThatThrownBy(() -> ReportSpecification.assertNoActiveReport(Optional.of(active)))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    @DisplayName("allow when closed")
    void allowClosed() {
        Report closed = Report.builder()
                .reporterId(1L).targetType(ReportTargetType.REVIEW).targetId(2L)
                .reportType(ReportType.FRAUD).status(ReportStatus.CLOSED).build();
        ReportSpecification.assertNoActiveReport(Optional.of(closed));
        assertThat(closed.isActive()).isFalse();
    }
}
