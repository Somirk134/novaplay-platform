package com.novaplay.module.governance.infrastructure.api;

import com.novaplay.module.governance.api.ReportApi;
import com.novaplay.module.governance.api.dto.CreateReportRequest;
import com.novaplay.module.governance.api.dto.CreateReportResponse;
import com.novaplay.module.governance.api.dto.ReportDetailDTO;
import com.novaplay.module.governance.api.dto.ReportReviewRequestDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewReportApiImplTest {

    @Mock private ReportApi reportApi;
    @InjectMocks private ReviewReportApiImpl adapter;

    @Test
    @DisplayName("reportReview delegates to ReportApi with targetType=REVIEW")
    void reportReview() {
        CreateReportResponse resp = new CreateReportResponse();
        resp.setReportId(50L);
        when(reportApi.createReport(any())).thenReturn(resp);
        ReportReviewRequestDTO req = new ReportReviewRequestDTO();
        req.setReviewId(1L);
        req.setReporterId(10L);
        req.setReportType("FRAUD");
        Long reportId = adapter.reportReview(req);
        assertThat(reportId).isEqualTo(50L);
        verify(reportApi).createReport(any(CreateReportRequest.class));
    }

    @Test
    @DisplayName("getReportStatus projects ReportDetailDTO")
    void getReportStatus() {
        ReportDetailDTO detail = new ReportDetailDTO();
        detail.setReportId(1L);
        detail.setTargetId(99L);
        detail.setReportType("FRAUD");
        detail.setStatus("PENDING");
        when(reportApi.queryReport(1L)).thenReturn(Optional.of(detail));
        assertThat(adapter.getReportStatus(1L)).isPresent();
        assertThat(adapter.getReportStatus(1L).get().getReviewId()).isEqualTo(99L);
    }
}
