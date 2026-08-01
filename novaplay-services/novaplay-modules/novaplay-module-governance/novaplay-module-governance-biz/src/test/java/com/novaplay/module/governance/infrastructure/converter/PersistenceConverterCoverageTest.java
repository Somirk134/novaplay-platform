package com.novaplay.module.governance.infrastructure.converter;

import com.novaplay.module.governance.domain.enums.*;
import com.novaplay.module.governance.domain.model.*;
import com.novaplay.module.governance.infrastructure.persistence.dataobject.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PersistenceConverterCoverageTest {
    @Test void reportConverter() {
        GovReportDO d = new GovReportDO();
        d.setId(1L); d.setReporterId(2L); d.setTargetType("POST"); d.setTargetId(3L);
        d.setReportType("FRAUD"); d.setReason("r"); d.setStatus("CLOSED"); d.setResult("ACCEPTED");
        d.setClosedAt(LocalDateTime.now()); d.setOperatorId(9L);
        d.setCreateTime(LocalDateTime.now()); d.setUpdateTime(LocalDateTime.now());
        GovReportEvidenceDO e = new GovReportEvidenceDO();
        e.setId(11L); e.setReportId(1L); e.setOssFileId(22L); e.setSortOrder(0);
        Report report = ReportPersistenceConverter.toDomain(d, List.of(e));
        assertEquals(1L, report.getId());
        assertEquals(1, report.getEvidences().size());
        assertNotNull(ReportPersistenceConverter.toDomain(d, null));
        GovReportDO d2 = ReportPersistenceConverter.toDO(report);
        assertEquals("POST", d2.getTargetType());
        Report noId = Report.builder().reporterId(2L).targetType(ReportTargetType.COMMENT).targetId(3L)
                .reportType(ReportType.HARASSMENT).status(ReportStatus.PENDING).evidences(new ArrayList<>()).build();
        assertNull(ReportPersistenceConverter.toDO(noId).getId());
        assertNull(ReportPersistenceConverter.toDO(noId).getResult());
        Evidence ev = Evidence.builder().ossFileId(1L).sortOrder(2).build();
        assertEquals(9L, ReportPersistenceConverter.toEvidenceDO(ev, 9L).getReportId());

        GovOutboxEventDO od = new GovOutboxEventDO();
        od.setId(1L); od.setEventId("e"); od.setEventType("T"); od.setRoutingKey("rk");
        od.setPayloadJson("{}"); od.setAggregateType("REPORT"); od.setAggregateId(1L);
        od.setStatus("PENDING"); od.setRetryCount(1); od.setNextRetryAt(LocalDateTime.now());
        assertEquals("e", ReportPersistenceConverter.toOutbox(od).getEventId());
        od.setRetryCount(null);
        assertEquals(0, ReportPersistenceConverter.toOutbox(od).getRetryCount());
        GovOutboxEvent event = GovOutboxEvent.builder().eventId("e2").eventType("T").routingKey("rk")
                .payloadJson("{}").aggregateType("REPORT").aggregateId(1L)
                .status(GovOutboxStatus.PENDING).retryCount(0).build();
        assertNull(ReportPersistenceConverter.toOutboxDO(event).getId());
        event = GovOutboxEvent.builder().id(5L).eventId("e2").eventType("T").routingKey("rk")
                .payloadJson("{}").aggregateType("REPORT").aggregateId(1L)
                .status(GovOutboxStatus.SENT).retryCount(1).sentAt(LocalDateTime.now()).lastError("x").build();
        assertEquals(5L, ReportPersistenceConverter.toOutboxDO(event).getId());
    }

    @Test void reviewConverter() {
        GovReviewDO d = new GovReviewDO();
        d.setId(1L); d.setOrderId(2L); d.setUserId(3L); d.setCompanionId(4L); d.setStudioId(5L);
        d.setOverallScore(BigDecimal.ONE); d.setContent("c"); d.setStatus("APPROVED");
        d.setIsAnonymous(true); d.setLikeCount(null); d.setImageCount(null);
        d.setCreateTime(LocalDateTime.now());
        Review review = ReviewPersistenceConverter.toReviewDomain(d, null, null, null);
        assertEquals(0, review.getLikeCount());
        d.setLikeCount(2); d.setImageCount(1); d.setIsAnonymous(false); d.setIsDefault(true);
        GovReviewDimensionDO dim = new GovReviewDimensionDO();
        dim.setId(1L); dim.setReviewId(1L); dim.setDimensionCode("SKILL"); dim.setScore(BigDecimal.valueOf(5));
        GovReviewTagDO tag = new GovReviewTagDO(); tag.setId(1L); tag.setReviewId(1L); tag.setTagCode("T");
        GovReviewMediaDO media = new GovReviewMediaDO();
        media.setId(1L); media.setReviewId(1L); media.setMediaType("IMAGE"); media.setOssFileId(1L); media.setSortOrder(0);
        assertEquals(2, ReviewPersistenceConverter.toReviewDomain(d, List.of(dim), List.of(tag), List.of(media)).getLikeCount());
        Review full = Review.builder().id(1L).orderId(2L).userId(3L).companionId(4L).studioId(5L)
                .overallScore(BigDecimal.ONE).content("c").status(ReviewStatus.APPROVED).anonymous(false)
                .likeCount(1).imageCount(1).dimensions(new ArrayList<>()).tags(new ArrayList<>())
                .media(new ArrayList<>()).createdAt(LocalDateTime.now()).build();
        assertEquals(2L, ReviewPersistenceConverter.toReviewDO(full).getOrderId());

        assertEquals(DimensionCode.SKILL, ReviewPersistenceConverter.toDimensionDomain(dim).getDimensionCode());
        ReviewDimension rd = ReviewDimension.builder().dimensionCode(DimensionCode.SKILL).score(BigDecimal.valueOf(5)).build();
        assertEquals("SKILL", ReviewPersistenceConverter.toDimensionDO(rd, 1L).getDimensionCode());
        assertEquals("T", ReviewPersistenceConverter.toTagDomain(tag).getTagCode());
        assertEquals("T", ReviewPersistenceConverter.toTagDO(ReviewTag.builder().tagCode("T").build(), 1L).getTagCode());
        assertEquals(MediaType.IMAGE, ReviewPersistenceConverter.toMediaDomain(media).getMediaType());
        ReviewMedia rm = ReviewMedia.builder().mediaType(MediaType.IMAGE).ossFileId(1L).sortOrder(1).build();
        assertEquals(1L, ReviewPersistenceConverter.toMediaDO(rm, 1L).getOssFileId());

        GovReviewAppendDO append = new GovReviewAppendDO();
        append.setId(1L); append.setReviewId(2L); append.setContent("a"); append.setAppendAt(LocalDateTime.now());
        assertEquals(1L, ReviewPersistenceConverter.toAppendDomain(append).getId());
        assertEquals(2L, ReviewPersistenceConverter.toAppendDO(
                ReviewAppend.builder().reviewId(2L).content("a").appendAt(LocalDateTime.now()).build()).getReviewId());

        GovReviewReplyDO reply = new GovReviewReplyDO();
        reply.setId(1L); reply.setReviewId(2L); reply.setCompanionId(3L); reply.setReplierId(4L);
        reply.setReplyType("COMPANION"); reply.setReplyStatus("NORMAL"); reply.setContent("r");
        assertEquals(1L, ReviewPersistenceConverter.toReplyDomain(reply).getId());
        ReviewReply rr = ReviewReply.builder().id(1L).reviewId(2L).companionId(3L).replierId(4L)
                .replyType(ReplyType.COMPANION).replyStatus(ReplyStatus.NORMAL).content("r").build();
        assertEquals("COMPANION", ReviewPersistenceConverter.toReplyDO(rr).getReplyType());

        GovReviewLikeDO like = new GovReviewLikeDO();
        like.setId(1L); like.setReviewId(2L); like.setUserId(3L); like.setLiked(true);
        assertEquals(1L, ReviewPersistenceConverter.toLikeDomain(like).getId());
        assertEquals(2L, ReviewPersistenceConverter.toLikeDO(
                ReviewLike.builder().reviewId(2L).userId(3L).liked(true).build()).getReviewId());

        GovReportDO report = new GovReportDO();
        report.setId(1L); report.setReporterId(2L); report.setTargetType("REVIEW"); report.setTargetId(3L);
        report.setReportType("FRAUD"); report.setStatus("PENDING");
        assertEquals(1L, ReviewPersistenceConverter.toReportDomain(report, null).getId());
        ReviewReport rrp = ReviewReport.builder().id(1L).reporterId(2L).targetType(ReportTargetType.REVIEW)
                .targetId(3L).reportType(ReportType.FRAUD).status(ReportStatus.PENDING).build();
        assertEquals(3L, ReviewPersistenceConverter.toReportDO(rrp).getTargetId());
        assertEquals(9L, ReviewPersistenceConverter.toEvidenceDO(
                ReportEvidence.builder().ossFileId(1L).build(), 9L).getReportId());
    }
}
