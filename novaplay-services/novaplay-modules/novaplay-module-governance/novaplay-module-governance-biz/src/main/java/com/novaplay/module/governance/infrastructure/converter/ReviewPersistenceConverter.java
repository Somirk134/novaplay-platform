package com.novaplay.module.governance.infrastructure.converter;

import com.novaplay.module.governance.domain.enums.*;
import com.novaplay.module.governance.domain.model.*;
import com.novaplay.module.governance.infrastructure.persistence.dataobject.*;

import java.util.ArrayList;
import java.util.List;

public final class ReviewPersistenceConverter {

    private ReviewPersistenceConverter() {}

    public static Review toReviewDomain(GovReviewDO d, List<GovReviewDimensionDO> dims,
                                        List<GovReviewTagDO> tags, List<GovReviewMediaDO> media) {
        List<ReviewDimension> dimensions = dims == null ? new ArrayList<>() : dims.stream()
                .map(ReviewPersistenceConverter::toDimensionDomain).toList();
        List<ReviewTag> tagList = tags == null ? new ArrayList<>() : tags.stream()
                .map(ReviewPersistenceConverter::toTagDomain).toList();
        List<ReviewMedia> mediaList = media == null ? new ArrayList<>() : media.stream()
                .map(ReviewPersistenceConverter::toMediaDomain).toList();
        return Review.builder()
                .id(d.getId())
                .orderId(d.getOrderId())
                .userId(d.getUserId())
                .companionId(d.getCompanionId())
                .studioId(d.getStudioId())
                .overallScore(d.getOverallScore())
                .content(d.getContent())
                .status(ReviewStatus.valueOf(d.getStatus()))
                .anonymous(Boolean.TRUE.equals(d.getIsAnonymous()))
                .appendTime(d.getAppendTime())
                .likeCount(d.getLikeCount() == null ? 0 : d.getLikeCount())
                .imageCount(d.getImageCount() == null ? 0 : d.getImageCount())
                .defaultReview(Boolean.TRUE.equals(d.getIsDefault()))
                .auditTaskId(d.getAuditTaskId())
                .rejectReason(d.getRejectReason())
                .approvedAt(d.getApprovedAt())
                .hiddenAt(d.getHiddenAt())
                .hiddenReason(d.getHiddenReason())
                .extJson(d.getExtJson())
                .dimensions(new ArrayList<>(dimensions))
                .tags(new ArrayList<>(tagList))
                .media(new ArrayList<>(mediaList))
                .createdAt(d.getCreateTime())
                .build();
    }

    public static GovReviewDO toReviewDO(Review review) {
        GovReviewDO d = new GovReviewDO();
        d.setOrderId(review.getOrderId());
        d.setUserId(review.getUserId());
        d.setCompanionId(review.getCompanionId());
        d.setStudioId(review.getStudioId());
        d.setOverallScore(review.getOverallScore());
        d.setContent(review.getContent());
        d.setStatus(review.getStatus().name());
        d.setIsAnonymous(review.isAnonymous());
        d.setAppendTime(review.getAppendTime());
        d.setLikeCount(review.getLikeCount());
        d.setImageCount(review.getImageCount());
        d.setIsDefault(review.isDefaultReview());
        d.setAuditTaskId(review.getAuditTaskId());
        d.setRejectReason(review.getRejectReason());
        d.setApprovedAt(review.getApprovedAt());
        d.setHiddenAt(review.getHiddenAt());
        d.setHiddenReason(review.getHiddenReason());
        d.setExtJson(review.getExtJson());
        return d;
    }

    public static ReviewDimension toDimensionDomain(GovReviewDimensionDO d) {
        return ReviewDimension.builder()
                .id(d.getId()).reviewId(d.getReviewId())
                .dimensionCode(DimensionCode.valueOf(d.getDimensionCode()))
                .score(d.getScore()).build();
    }

    public static GovReviewDimensionDO toDimensionDO(ReviewDimension dim, Long reviewId) {
        GovReviewDimensionDO d = new GovReviewDimensionDO();
        d.setReviewId(reviewId);
        d.setDimensionCode(dim.getDimensionCode().name());
        d.setScore(dim.getScore());
        return d;
    }

    public static ReviewTag toTagDomain(GovReviewTagDO d) {
        return ReviewTag.builder().id(d.getId()).reviewId(d.getReviewId()).tagCode(d.getTagCode()).build();
    }

    public static GovReviewTagDO toTagDO(ReviewTag tag, Long reviewId) {
        GovReviewTagDO d = new GovReviewTagDO();
        d.setReviewId(reviewId);
        d.setTagCode(tag.getTagCode());
        return d;
    }

    public static ReviewMedia toMediaDomain(GovReviewMediaDO d) {
        return ReviewMedia.builder()
                .id(d.getId()).reviewId(d.getReviewId())
                .mediaType(MediaType.valueOf(d.getMediaType()))
                .ossFileId(d.getOssFileId()).mediaUrl(d.getMediaUrl())
                .thumbUrl(d.getThumbUrl()).durationSec(d.getDurationSec())
                .sortOrder(d.getSortOrder()).build();
    }

    public static GovReviewMediaDO toMediaDO(ReviewMedia m, Long reviewId) {
        GovReviewMediaDO d = new GovReviewMediaDO();
        d.setReviewId(reviewId);
        d.setMediaType(m.getMediaType().name());
        d.setOssFileId(m.getOssFileId());
        d.setMediaUrl(m.getMediaUrl());
        d.setThumbUrl(m.getThumbUrl());
        d.setDurationSec(m.getDurationSec());
        d.setSortOrder(m.getSortOrder());
        return d;
    }

    public static ReviewAppend toAppendDomain(GovReviewAppendDO d) {
        return ReviewAppend.builder()
                .id(d.getId()).reviewId(d.getReviewId())
                .content(d.getContent()).appendAt(d.getAppendAt()).build();
    }

    public static GovReviewAppendDO toAppendDO(ReviewAppend a) {
        GovReviewAppendDO d = new GovReviewAppendDO();
        d.setReviewId(a.getReviewId());
        d.setContent(a.getContent());
        d.setAppendAt(a.getAppendAt());
        return d;
    }

    public static ReviewReply toReplyDomain(GovReviewReplyDO d) {
        return ReviewReply.builder()
                .id(d.getId()).reviewId(d.getReviewId())
                .companionId(d.getCompanionId()).replierId(d.getReplierId())
                .replyType(ReplyType.valueOf(d.getReplyType()))
                .replyStatus(ReplyStatus.valueOf(d.getReplyStatus()))
                .content(d.getContent()).build();
    }

    public static GovReviewReplyDO toReplyDO(ReviewReply r) {
        GovReviewReplyDO d = new GovReviewReplyDO();
        d.setReviewId(r.getReviewId());
        d.setCompanionId(r.getCompanionId());
        d.setReplierId(r.getReplierId());
        d.setReplyType(r.getReplyType().name());
        d.setReplyStatus(r.getReplyStatus().name());
        d.setContent(r.getContent());
        return d;
    }

    public static ReviewLike toLikeDomain(GovReviewLikeDO d) {
        return ReviewLike.builder()
                .id(d.getId()).reviewId(d.getReviewId())
                .userId(d.getUserId()).liked(Boolean.TRUE.equals(d.getLiked())).build();
    }

    public static GovReviewLikeDO toLikeDO(ReviewLike like) {
        GovReviewLikeDO d = new GovReviewLikeDO();
        d.setReviewId(like.getReviewId());
        d.setUserId(like.getUserId());
        d.setLiked(like.isLiked());
        return d;
    }

    public static ReviewReport toReportDomain(GovReportDO d, List<GovReportEvidenceDO> evidences) {
        List<ReportEvidence> evidenceList = evidences == null ? new ArrayList<>() : evidences.stream()
                .map(e -> ReportEvidence.builder().id(e.getId()).reportId(e.getReportId())
                        .ossFileId(e.getOssFileId()).build()).toList();
        return ReviewReport.builder()
                .id(d.getId()).reporterId(d.getReporterId())
                .targetType(ReportTargetType.valueOf(d.getTargetType()))
                .targetId(d.getTargetId())
                .reportType(ReportType.valueOf(d.getReportType()))
                .status(ReportStatus.valueOf(d.getStatus()))
                .evidences(new ArrayList<>(evidenceList))
                .build();
    }

    public static GovReportDO toReportDO(ReviewReport report) {
        GovReportDO d = new GovReportDO();
        d.setReporterId(report.getReporterId());
        d.setTargetType(report.getTargetType().name());
        d.setTargetId(report.getTargetId());
        d.setReportType(report.getReportType().name());
        d.setStatus(report.getStatus().name());
        return d;
    }

    public static GovReportEvidenceDO toEvidenceDO(ReportEvidence e, Long reportId) {
        GovReportEvidenceDO d = new GovReportEvidenceDO();
        d.setReportId(reportId);
        d.setOssFileId(e.getOssFileId());
        return d;
    }
}
