package com.novaplay.module.governance.application.service;

import com.novaplay.common.cache.CacheService;
import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.governance.api.dto.ReportDetailDTO;
import com.novaplay.module.governance.application.command.*;
import com.novaplay.module.governance.application.query.*;
import com.novaplay.module.governance.domain.enums.*;
import com.novaplay.module.governance.domain.gateway.OrderGateway;
import com.novaplay.module.governance.domain.gateway.ReportCacheGateway;
import com.novaplay.module.governance.domain.gateway.ReviewCacheGateway;
import com.novaplay.module.governance.domain.model.*;
import com.novaplay.module.governance.domain.repository.*;
import com.novaplay.module.governance.domain.service.ReportDomainService;
import com.novaplay.module.governance.domain.service.ReviewDomainService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplicationServicesCoverageTest {
    @Mock ReviewRepository reviewRepository;
    @Mock ReviewDimensionRepository dimensionRepository;
    @Mock ReviewTagRepository tagRepository;
    @Mock ReviewMediaRepository mediaRepository;
    @Mock ReviewAppendRepository appendRepository;
    @Mock ReviewReplyRepository replyRepository;
    @Mock ReviewLikeRepository likeRepository;
    @Mock ReviewDomainService reviewDomainService;
    @Mock ReviewCacheGateway reviewCacheGateway;
    @Mock DomainEventPublisher eventPublisher;
    @Mock CacheService cacheService;
    @Mock OrderGateway orderGateway;
    @Mock ReportRepository reportRepository;
    @Mock ReportDomainService reportDomainService;
    @Mock ReportCacheGateway reportCacheGateway;
    @Mock OutboxRepository outboxRepository;
    Clock clock = Clock.fixed(Instant.parse("2026-08-01T00:00:00Z"), ZoneId.of("UTC"));

    ReviewApplicationService reviewApp;
    ReviewQueryApplicationService reviewQuery;
    ReviewStatisticsApplicationService reviewStats;
    ReportApplicationService reportApp;
    OutboxApplicationService outboxApp;

    @BeforeEach void setUp() {
        reviewApp = new ReviewApplicationService(reviewRepository, dimensionRepository, tagRepository,
                mediaRepository, appendRepository, replyRepository, likeRepository,
                reviewDomainService, reviewCacheGateway, eventPublisher, clock);
        reviewQuery = new ReviewQueryApplicationService(reviewRepository, appendRepository, replyRepository,
                dimensionRepository, tagRepository, mediaRepository, reviewCacheGateway, orderGateway,
                reviewDomainService, cacheService, clock);
        reviewStats = new ReviewStatisticsApplicationService(reviewRepository, reviewCacheGateway, eventPublisher);
        reportApp = new ReportApplicationService(reportRepository, reportDomainService, reportCacheGateway, clock);
        outboxApp = new OutboxApplicationService(outboxRepository);
    }

    private Review pendingReview() {
        return Review.builder().id(1L).orderId(10L).userId(20L).companionId(30L).studioId(40L)
                .overallScore(BigDecimal.valueOf(5)).content("c").status(ReviewStatus.PENDING)
                .anonymous(false).likeCount(0).imageCount(0)
                .dimensions(new ArrayList<>()).tags(new ArrayList<>()).media(new ArrayList<>())
                .createdAt(LocalDateTime.now(clock)).build();
    }

    private Review approvedReview() {
        return Review.builder().id(1L).orderId(10L).userId(20L).companionId(30L).studioId(40L)
                .overallScore(BigDecimal.valueOf(5)).content("c").status(ReviewStatus.APPROVED)
                .anonymous(false).likeCount(1).imageCount(0)
                .dimensions(new ArrayList<>()).tags(new ArrayList<>()).media(new ArrayList<>())
                .createdAt(LocalDateTime.now(clock)).build();
    }

    @Test void reviewLifecycle() {
        Review review = approvedReview();
        when(reviewRepository.findById(1L)).thenReturn(Optional.of(review));
        when(appendRepository.save(any())).thenAnswer(i -> {
            ReviewAppend a = i.getArgument(0);
            return ReviewAppend.builder().id(99L).reviewId(a.getReviewId())
                    .content(a.getContent()).appendAt(a.getAppendAt()).build();
        });
        AppendReviewCommand ac = new AppendReviewCommand();
        ac.setReviewId(1L); ac.setUserId(20L); ac.setContent("ap");
        doNothing().when(reviewDomainService).assertCanAppend(any(), eq(20L));
        assertEquals(99L, reviewApp.append(ac));

        when(replyRepository.findByReviewId(1L)).thenReturn(Optional.empty());
        when(replyRepository.save(any())).thenAnswer(i -> {
            ReviewReply r = i.getArgument(0);
            return ReviewReply.builder().id(88L).reviewId(r.getReviewId()).companionId(r.getCompanionId())
                    .replierId(r.getReplierId()).replyType(r.getReplyType()).replyStatus(r.getReplyStatus())
                    .content(r.getContent()).build();
        });
        ReplyReviewCommand rc = new ReplyReviewCommand();
        rc.setReviewId(1L); rc.setReplierId(30L); rc.setReplyType("COMPANION"); rc.setContent("ok");
        assertEquals(88L, reviewApp.reply(rc));
        when(replyRepository.findByReviewId(1L)).thenReturn(Optional.of(ReviewReply.builder().id(1L).build()));
        assertThrows(BusinessException.class, () -> reviewApp.reply(rc));

        Review likeTarget = approvedReview();
        when(reviewRepository.findById(1L)).thenReturn(Optional.of(likeTarget));
        when(likeRepository.exists(1L, 20L)).thenReturn(false);
        LikeReviewCommand lc = new LikeReviewCommand(); lc.setReviewId(1L); lc.setUserId(20L);
        reviewApp.like(lc);
        when(likeRepository.exists(1L, 20L)).thenReturn(true);
        assertThrows(BusinessException.class, () -> reviewApp.like(lc));

        when(likeRepository.findByReviewIdAndUserId(1L, 20L)).thenReturn(Optional.of(
                ReviewLike.builder().id(7L).reviewId(1L).userId(20L).liked(true).build()));
        UnlikeReviewCommand uc = new UnlikeReviewCommand(); uc.setReviewId(1L); uc.setUserId(20L);
        reviewApp.unlike(uc);
        when(likeRepository.findByReviewIdAndUserId(1L, 20L)).thenReturn(Optional.empty());
        assertThrows(BusinessException.class, () -> reviewApp.unlike(uc));

        Review pending = pendingReview();
        when(reviewRepository.findById(1L)).thenReturn(Optional.of(pending));
        RejectReviewCommand rej = new RejectReviewCommand();
        rej.setReviewId(1L); rej.setAuditorId(1L); rej.setReason("bad");
        reviewApp.reject(rej);

        Review toHide = approvedReview();
        when(reviewRepository.findById(1L)).thenReturn(Optional.of(toHide));
        HideReviewCommand hc = new HideReviewCommand();
        hc.setReviewId(1L); hc.setOperatorId(1L); hc.setReason("h");
        reviewApp.hide(hc);

        Review hidden = Review.builder().id(1L).orderId(10L).userId(20L).companionId(30L).studioId(null)
                .overallScore(BigDecimal.ONE).status(ReviewStatus.HIDDEN).anonymous(false).likeCount(0).imageCount(0)
                .dimensions(new ArrayList<>()).tags(new ArrayList<>()).media(new ArrayList<>()).build();
        when(reviewRepository.findById(1L)).thenReturn(Optional.of(hidden));
        RestoreReviewCommand restore = new RestoreReviewCommand();
        restore.setReviewId(1L); restore.setOperatorId(1L);
        reviewApp.restore(restore);

        Review del = approvedReview();
        when(reviewRepository.findById(1L)).thenReturn(Optional.of(del));
        DeleteReviewCommand dc = new DeleteReviewCommand();
        dc.setReviewId(1L); dc.setOperatorId(1L); dc.setReason("d");
        reviewApp.delete(dc);

        when(reviewRepository.findById(404L)).thenReturn(Optional.empty());
        DeleteReviewCommand missing = new DeleteReviewCommand();
        missing.setReviewId(404L); missing.setOperatorId(1L);
        assertThrows(BusinessException.class, () -> reviewApp.delete(missing));
    }

    @Test void reviewQueryAndStats() {
        Review review = approvedReview();
        when(cacheService.get(anyString(), eq(com.novaplay.module.governance.api.dto.ReviewDetailDTO.class)))
                .thenReturn(Optional.empty());
        when(reviewRepository.findById(1L)).thenReturn(Optional.of(review));
        when(dimensionRepository.findByReviewId(1L)).thenReturn(List.of());
        when(tagRepository.findByReviewId(1L)).thenReturn(List.of());
        when(mediaRepository.findByReviewId(1L)).thenReturn(List.of());
        when(appendRepository.findByReviewId(1L)).thenReturn(Optional.empty());
        when(replyRepository.findByReviewId(1L)).thenReturn(Optional.empty());
        QueryReviewQuery q = new QueryReviewQuery(); q.setReviewId(1L);
        assertNotNull(reviewQuery.getById(q));
        when(cacheService.get(anyString(), eq(com.novaplay.module.governance.api.dto.ReviewDetailDTO.class)))
                .thenReturn(Optional.of(new com.novaplay.module.governance.api.dto.ReviewDetailDTO()));
        assertNotNull(reviewQuery.getById(q));

        when(reviewRepository.count(any())).thenReturn(1L);
        when(reviewRepository.search(any(), anyInt(), anyInt())).thenReturn(List.of(review));
        CompanionReviewListQuery cq = new CompanionReviewListQuery();
        cq.setCompanionId(30L); cq.setPage(-1); cq.setSize(0);
        assertEquals(1, reviewQuery.listByCompanion(cq).getList().size());
        StudioReviewListQuery sq = new StudioReviewListQuery();
        sq.setStudioId(40L); sq.setPage(0); sq.setSize(10);
        assertEquals(1, reviewQuery.listByStudio(sq).getList().size());
        ReviewListQuery uq = new ReviewListQuery();
        uq.setUserId(20L); uq.setPage(0); uq.setSize(10);
        assertEquals(1, reviewQuery.listByUser(uq).getList().size());

        when(reviewRepository.findByOrderId(10L)).thenReturn(Optional.of(review));
        OrderReviewQuery oq = new OrderReviewQuery(); oq.setOrderId(10L);
        assertTrue(reviewQuery.getByOrder(oq).isPresent());

        CheckReviewableQuery cr = new CheckReviewableQuery();
        cr.setOrderId(10L); cr.setUserId(20L);
        doThrow(new BusinessException(ReviewErrorCode.APPEND_NOT_ALLOWED))
                .when(reviewDomainService).assertCanAppend(any(), eq(20L));
        assertFalse(reviewQuery.checkReviewable(cr).isCanReview());

        Review noAppend = Review.builder().id(2L).orderId(11L).userId(20L).companionId(30L)
                .overallScore(BigDecimal.ONE).status(ReviewStatus.PENDING).anonymous(false).likeCount(0).imageCount(0)
                .dimensions(new ArrayList<>()).tags(new ArrayList<>()).media(new ArrayList<>()).build();
        when(reviewRepository.findByOrderId(11L)).thenReturn(Optional.of(noAppend));
        cr.setOrderId(11L);
        assertFalse(reviewQuery.checkReviewable(cr).isCanAppend());

        when(reviewRepository.findByOrderId(12L)).thenReturn(Optional.empty());
        when(orderGateway.isReviewable(12L, 20L)).thenReturn(true);
        cr.setOrderId(12L);
        assertTrue(reviewQuery.checkReviewable(cr).isCanReview());
        when(orderGateway.isReviewable(13L, 20L)).thenReturn(false);
        cr.setOrderId(13L);
        assertFalse(reviewQuery.checkReviewable(cr).isCanReview());

        when(reviewCacheGateway.getStatistics("COMPANION", 30L)).thenReturn(Optional.empty());
        ReviewStatisticsQuery stq = new ReviewStatisticsQuery();
        stq.setTargetType("COMPANION"); stq.setTargetId(30L);
        assertEquals(0L, reviewQuery.getStatistics(stq).getReviewCount());

        when(reviewRepository.search(any(), eq(0), eq(10000))).thenReturn(List.of(approvedReview(),
                Review.builder().id(2L).overallScore(BigDecimal.valueOf(3)).status(ReviewStatus.APPROVED)
                        .dimensions(new ArrayList<>()).tags(new ArrayList<>()).media(new ArrayList<>()).build()));
        assertEquals(2L, reviewStats.computeCompanionStats(30L).getReviewCount());
        when(reviewRepository.search(any(), eq(0), eq(10000))).thenReturn(List.of());
        assertEquals(0L, reviewStats.computeStudioStats(40L).getReviewCount());
        reviewStats.recalculate(null, 30L, 40L, "X");
        when(reviewRepository.findById(1L)).thenReturn(Optional.of(approvedReview()));
        reviewStats.recalculate(1L, null, null, "X");
    }

    @Test void reportAppAndOutbox() {
        when(reportRepository.findActiveByReporterAndTarget(10L, "POST", 1L)).thenReturn(Optional.empty());
        when(reportRepository.save(any(), anyList())).thenAnswer(inv -> {
            Report r = inv.getArgument(0);
            return Report.builder().id(100L).reporterId(r.getReporterId()).targetType(r.getTargetType())
                    .targetId(r.getTargetId()).reportType(r.getReportType()).status(ReportStatus.PENDING)
                    .evidences(r.getEvidences()).createdAt(LocalDateTime.now(clock)).build();
        });
        CreateReportCommand create = new CreateReportCommand();
        create.setReporterId(10L); create.setTargetType("POST"); create.setTargetId(1L);
        create.setReportType("FRAUD"); create.setEvidence(List.of(1L));
        assertEquals(100L, reportApp.createReport(create).getReportId());

        ReportDetailDTO cached = new ReportDetailDTO(); cached.setReportId(100L);
        when(reportCacheGateway.getDetail(100L)).thenReturn(Optional.of(cached));
        QueryReportQuery qq = new QueryReportQuery(); qq.setReportId(100L);
        assertTrue(reportApp.queryReport(qq).isPresent());

        when(reportCacheGateway.getDetail(101L)).thenReturn(Optional.empty());
        Report report = Report.builder().id(101L).reporterId(10L).targetType(ReportTargetType.REVIEW).targetId(9L)
                .reportType(ReportType.FRAUD).status(ReportStatus.PENDING).evidences(new ArrayList<>())
                .createdAt(LocalDateTime.now(clock)).updatedAt(LocalDateTime.now(clock)).build();
        when(reportRepository.findById(101L)).thenReturn(Optional.of(report));
        QueryReportQuery qq2 = new QueryReportQuery(); qq2.setReportId(101L);
        assertTrue(reportApp.queryReport(qq2).isPresent());

        CancelReportCommand cancel = new CancelReportCommand();
        cancel.setReportId(101L); cancel.setReporterId(10L);
        reportApp.cancelReport(cancel);
        Report cancelled = Report.builder().id(101L).reporterId(10L).targetType(ReportTargetType.REVIEW).targetId(9L)
                .reportType(ReportType.FRAUD).status(ReportStatus.CLOSED).result(ReportResult.CANCELLED)
                .evidences(new ArrayList<>()).build();
        when(reportRepository.findById(101L)).thenReturn(Optional.of(cancelled));
        reportApp.cancelReport(cancel);

        Report pending = Report.builder().id(102L).reporterId(10L).targetType(ReportTargetType.POST).targetId(1L)
                .reportType(ReportType.FRAUD).status(ReportStatus.PENDING).evidences(new ArrayList<>()).build();
        when(reportRepository.findById(102L)).thenReturn(Optional.of(pending));
        AcceptReportCommand accept = new AcceptReportCommand();
        accept.setReportId(102L); accept.setOperatorId(1L);
        reportApp.acceptReport(accept);

        Report inReview = Report.builder().id(103L).reporterId(10L).targetType(ReportTargetType.POST).targetId(1L)
                .reportType(ReportType.FRAUD).status(ReportStatus.IN_REVIEW).evidences(new ArrayList<>()).build();
        when(reportRepository.findById(103L)).thenReturn(Optional.of(inReview));
        CloseReportCommand close = new CloseReportCommand();
        close.setReportId(103L); close.setOperatorId(1L); close.setResult("ACCEPTED");
        reportApp.closeReport(close);
        CloseReportCommand bad = new CloseReportCommand();
        bad.setReportId(103L); bad.setOperatorId(1L); bad.setResult("CANCELLED");
        when(reportRepository.findById(103L)).thenReturn(Optional.of(Report.builder().id(103L).reporterId(10L)
                .targetType(ReportTargetType.POST).targetId(1L).reportType(ReportType.FRAUD)
                .status(ReportStatus.IN_REVIEW).evidences(new ArrayList<>()).build()));
        assertThrows(BusinessException.class, () -> reportApp.closeReport(bad));

        when(reportRepository.countByTarget("POST", 1L)).thenReturn(
                new ReportRepository.ReportTargetStatistics(1, 0, 0, 0, LocalDateTime.now(clock)));
        QueryReportStatisticsQuery sq = new QueryReportStatisticsQuery();
        sq.setTargetType("POST"); sq.setTargetId(1L);
        assertEquals(1L, reportApp.queryReportStatistics(sq).getPendingCount());

        when(outboxRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        assertNotNull(outboxApp.enqueue("T", "rk", "REPORT", 1L, Map.of("a", 1)));
        when(reportRepository.findById(404L)).thenReturn(Optional.empty());
        assertThrows(BusinessException.class, () -> {
            CancelReportCommand c = new CancelReportCommand(); c.setReportId(404L); c.setReporterId(1L);
            reportApp.cancelReport(c);
        });
    }
}
