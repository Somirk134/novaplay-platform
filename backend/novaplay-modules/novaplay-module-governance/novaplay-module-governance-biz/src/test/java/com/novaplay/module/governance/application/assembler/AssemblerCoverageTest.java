package com.novaplay.module.governance.application.assembler;

import com.novaplay.module.governance.api.dto.*;
import com.novaplay.module.governance.application.command.CreateReviewCommand;
import com.novaplay.module.governance.domain.enums.*;
import com.novaplay.module.governance.domain.model.*;
import com.novaplay.module.governance.domain.repository.ReportRepository;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class AssemblerCoverageTest {
    @Test void reviewAssembler() {
        LocalDateTime now = LocalDateTime.now();
        Review review = Review.builder().id(1L).orderId(2L).userId(3L).companionId(4L).studioId(5L)
                .overallScore(BigDecimal.valueOf(4.5)).content("x".repeat(120)).status(ReviewStatus.APPROVED)
                .anonymous(false).likeCount(2).imageCount(1).appendTime(now).createdAt(now)
                .dimensions(new ArrayList<>(List.of(ReviewDimension.builder().dimensionCode(DimensionCode.SKILL).score(BigDecimal.valueOf(5)).build())))
                .tags(new ArrayList<>(List.of(ReviewTag.builder().tagCode("T1").build())))
                .media(new ArrayList<>(List.of(ReviewMedia.builder().mediaType(MediaType.IMAGE).ossFileId(9L)
                        .mediaUrl("u").thumbUrl("t").durationSec(1).sortOrder(0).build())))
                .build();
        ReviewAppend append = ReviewAppend.builder().id(11L).reviewId(1L).content("a").appendAt(now).build();
        ReviewReply reply = ReviewReply.builder().id(12L).reviewId(1L).companionId(4L).replierId(8L)
                .replyType(ReplyType.COMPANION).replyStatus(ReplyStatus.NORMAL).content("r").build();
        ReviewDetailDTO detail = ReviewAssembler.toDetailDTO(review, append, reply);
        assertEquals(1L, detail.getReviewId());
        assertNotNull(detail.getAppend());
        assertNotNull(detail.getReply());
        ReviewListItemDTO item = ReviewAssembler.toListItemDTO(review, true);
        assertTrue(item.getContent().length() <= 100);
        assertTrue(item.getHasReply());
        ReviewStatistics stats = ReviewStatistics.builder().targetType("COMPANION").targetId(4L)
                .avgRating(BigDecimal.ONE).reviewCount(1L).goodRate(BigDecimal.ONE).lastReviewAt(now).build();
        assertEquals(4L, ReviewAssembler.toCompanionStatsDTO(stats).getCompanionId());
        assertEquals(4L, ReviewAssembler.toStudioStatsDTO(ReviewStatistics.builder().targetType("STUDIO").targetId(4L)
                .avgRating(BigDecimal.ONE).reviewCount(1L).goodRate(BigDecimal.ONE).build()).getStudioId());
        assertTrue(ReviewAssembler.toDimensions(null).isEmpty());
        assertTrue(ReviewAssembler.toTags(null).isEmpty());
        assertTrue(ReviewAssembler.toMedia(null).isEmpty());
        CreateReviewCommand.DimensionItem di = new CreateReviewCommand.DimensionItem();
        di.setDimensionCode("SKILL"); di.setScore(BigDecimal.valueOf(5));
        assertEquals(1, ReviewAssembler.toDimensions(List.of(di)).size());
        assertEquals(1, ReviewAssembler.toTags(List.of("T")).size());
        CreateReviewCommand.MediaItem mi = new CreateReviewCommand.MediaItem();
        mi.setMediaType("IMAGE"); mi.setOssFileId(1L); mi.setSortOrder(0);
        assertEquals(1, ReviewAssembler.toMedia(List.of(mi)).size());
    }

    @Test void reportAssembler() {
        Report report = Report.builder().id(1L).reporterId(2L).targetType(ReportTargetType.POST).targetId(3L)
                .reportType(ReportType.FRAUD).reason("r").status(ReportStatus.CLOSED).result(ReportResult.ACCEPTED)
                .closedAt(LocalDateTime.now()).createdAt(LocalDateTime.now()).updatedAt(LocalDateTime.now())
                .evidences(new ArrayList<>(List.of(Evidence.builder().ossFileId(9L).sortOrder(0).build()))).build();
        assertEquals(1L, ReportAssembler.toCreateResponse(report).getReportId());
        assertEquals("ACCEPTED", ReportAssembler.toDetail(report).getResult());
        ReportStatisticsDTO s = ReportAssembler.toStatistics("POST", 3L,
                new ReportRepository.ReportTargetStatistics(1, 2, 3, 4, LocalDateTime.now()));
        assertEquals(1L, s.getPendingCount());
        Report pending = Report.builder().id(2L).reporterId(2L).targetType(ReportTargetType.REVIEW).targetId(3L)
                .reportType(ReportType.FRAUD).status(ReportStatus.PENDING).evidences(new ArrayList<>())
                .createdAt(LocalDateTime.now()).build();
        assertNull(ReportAssembler.toDetail(pending).getResult());
    }
}
