package com.novaplay.module.governance.infrastructure.api;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.module.governance.api.dto.*;
import com.novaplay.module.governance.application.service.ReportApplicationService;
import com.novaplay.module.governance.application.service.ReviewApplicationService;
import com.novaplay.module.governance.application.service.ReviewQueryApplicationService;
import com.novaplay.module.governance.application.service.ReviewStatisticsApplicationService;
import com.novaplay.module.governance.domain.gateway.ReviewCacheGateway;
import com.novaplay.module.governance.domain.model.ReviewStatistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApiImplCoverageTest {
    @Mock ReviewApplicationService reviewApplicationService;
    @Mock ReviewQueryApplicationService queryService;
    @Mock ReviewStatisticsApplicationService statisticsService;
    @Mock ReviewCacheGateway cacheGateway;
    @Mock ReportApplicationService reportApplicationService;

    ReviewApiImpl reviewApi;
    ReviewQueryApiImpl queryApi;
    ReviewStatisticsApiImpl statsApi;
    ReportApiImpl reportApi;

    @BeforeEach void init() {
        reviewApi = new ReviewApiImpl(reviewApplicationService);
        queryApi = new ReviewQueryApiImpl(queryService);
        statsApi = new ReviewStatisticsApiImpl(cacheGateway, statisticsService);
        reportApi = new ReportApiImpl(reportApplicationService);
    }

    @Test void reviewApiDelegates() {
        when(reviewApplicationService.create(any())).thenReturn(1L);
        CreateReviewRequestDTO req = new CreateReviewRequestDTO();
        req.setOrderId(1L); req.setUserId(2L); req.setOverallScore(BigDecimal.ONE);
        ReviewDimensionDTO d = new ReviewDimensionDTO(); d.setDimensionCode("SKILL"); d.setScore(BigDecimal.valueOf(5));
        req.setDimensions(List.of(d));
        ReviewTagDTO t = new ReviewTagDTO(); t.setTagCode("T");
        req.setTags(List.of(t));
        ReviewMediaDTO m = new ReviewMediaDTO(); m.setMediaType("IMAGE"); m.setOssFileId(1L);
        req.setMedia(List.of(m));
        assertEquals(1L, reviewApi.createReview(req));
        CreateReviewRequestDTO empty = new CreateReviewRequestDTO();
        empty.setOrderId(1L); empty.setUserId(2L); empty.setOverallScore(BigDecimal.ONE);
        reviewApi.createReview(empty);

        when(reviewApplicationService.append(any())).thenReturn(2L);
        AppendReviewRequestDTO ap = new AppendReviewRequestDTO();
        ap.setReviewId(1L); ap.setUserId(2L); ap.setContent("a");
        assertEquals(2L, reviewApi.appendReview(ap));
        when(reviewApplicationService.reply(any())).thenReturn(3L);
        ReplyReviewRequestDTO rp = new ReplyReviewRequestDTO();
        rp.setReviewId(1L); rp.setReplierId(2L); rp.setReplyType("COMPANION"); rp.setContent("r");
        assertEquals(3L, reviewApi.replyReview(rp));
        reviewApi.likeReview(1L, 2L);
        reviewApi.unlikeReview(1L, 2L);
        reviewApi.approveReview(1L, 9L);
        reviewApi.rejectReview(1L, 9L, "x");
        reviewApi.hideReview(1L, 9L, "x");
        reviewApi.restoreReview(1L, 9L);
        reviewApi.deleteReview(1L, 9L, "x");
    }

    @Test void queryStatsReportApi() {
        when(queryService.getById(any())).thenReturn(new ReviewDetailDTO());
        assertTrue(queryApi.getReviewById(1L, 2L).isPresent());
        when(queryService.listByCompanion(any())).thenReturn(PageResult.of(List.of(), 0, 0, 10));
        assertNotNull(queryApi.listByCompanion(1L, 0, 10, "time"));
        when(queryService.listByStudio(any())).thenReturn(PageResult.of(List.of(), 0, 0, 10));
        assertNotNull(queryApi.listByStudio(1L, 0, 10, "time"));
        when(queryService.listByUser(any())).thenReturn(PageResult.of(List.of(), 0, 0, 10));
        assertNotNull(queryApi.listByUser(1L, 0, 10));
        when(queryService.getByOrder(any())).thenReturn(Optional.of(new ReviewDetailDTO()));
        assertTrue(queryApi.getByOrderId(1L).isPresent());
        when(queryService.checkReviewable(any())).thenReturn(new ReviewableDTO());
        assertNotNull(queryApi.checkReviewable(1L, 2L));

        ReviewStatistics stats = ReviewStatistics.builder().targetType("COMPANION").targetId(1L)
                .avgRating(BigDecimal.ONE).reviewCount(1L).goodRate(BigDecimal.ONE).build();
        when(cacheGateway.getStatistics("COMPANION", 1L)).thenReturn(Optional.of(stats));
        assertEquals(1L, statsApi.getCompanionStats(1L).getCompanionId());
        when(cacheGateway.getStatistics("STUDIO", 2L)).thenReturn(Optional.empty());
        when(statisticsService.computeStudioStats(2L)).thenReturn(
                ReviewStatistics.builder().targetType("STUDIO").targetId(2L)
                        .avgRating(BigDecimal.ZERO).reviewCount(0L).goodRate(BigDecimal.ZERO).build());
        assertEquals(2L, statsApi.getStudioStats(2L).getStudioId());

        CreateReportRequest cr = new CreateReportRequest();
        cr.setTargetType("POST"); cr.setTargetId(1L); cr.setReportType("FRAUD"); cr.setReporterId(2L);
        CreateReportResponse resp = new CreateReportResponse(); resp.setReportId(9L);
        when(reportApplicationService.createReport(any())).thenReturn(resp);
        assertEquals(9L, reportApi.createReport(cr).getReportId());
        when(reportApplicationService.queryReport(any())).thenReturn(Optional.of(new ReportDetailDTO()));
        assertTrue(reportApi.queryReport(1L).isPresent());
        reportApi.cancelReport(1L, 2L);
        when(reportApplicationService.queryReportStatistics(any())).thenReturn(new ReportStatisticsDTO());
        assertNotNull(reportApi.queryReportStatistics("POST", 1L));
    }
}
