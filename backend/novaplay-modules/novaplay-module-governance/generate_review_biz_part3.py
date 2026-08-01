#!/usr/bin/env python3
"""Generate application layer files."""
import os

BASE = os.path.dirname(os.path.abspath(__file__))
BIZ = os.path.join(BASE, "novaplay-module-governance-biz", "src", "main", "java", "com", "novaplay", "module", "governance")

def w(rel, content):
    path = os.path.join(BIZ, rel)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        f.write(content.strip() + "\n")

cmds = [
    "CreateReview", "AppendReview", "ReplyReview", "LikeReview", "UnlikeReview",
    "ReportReview", "ApproveReview", "RejectReview", "HideReview", "RestoreReview", "DeleteReview"
]
for c in cmds:
    w(f"application/command/{c}Command.java", f'''
package com.novaplay.module.governance.application.command;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class {c}Command {{
    private Long reviewId;
    private Long orderId;
    private Long userId;
    private Long companionId;
    private Long studioId;
    private Long operatorId;
    private Long auditorId;
    private Long replierId;
    private Long reporterId;
    private BigDecimal overallScore;
    private String content;
    private Boolean isAnonymous;
    private String replyType;
    private String reportType;
    private String reason;
    private List<DimensionItem> dimensions;
    private List<String> tags;
    private List<MediaItem> media;
    private List<Long> evidenceOssFileIds;

    @Data public static class DimensionItem {{ private String dimensionCode; private BigDecimal score; }}
    @Data public static class MediaItem {{
        private String mediaType; private Long ossFileId; private String mediaUrl;
        private String thumbUrl; private Integer durationSec; private Integer sortOrder;
    }}
}}
''')

queries = {
    "QueryReviewQuery": "private Long reviewId; private Long viewerId;",
    "ReviewStatisticsQuery": "private String targetType; private Long targetId;",
    "ReviewListQuery": "private Long userId; private int page; private int size;",
    "CompanionReviewListQuery": "private Long companionId; private int page; private int size; private String sort;",
    "StudioReviewListQuery": "private Long studioId; private int page; private int size; private String sort;",
    "OrderReviewQuery": "private Long orderId;",
    "CheckReviewableQuery": "private Long orderId; private Long userId;",
}
for q, fields in queries.items():
    w(f"application/query/{q}.java", f'''
package com.novaplay.module.governance.application.query;

import lombok.Data;

@Data
public class {q} {{
    {fields}
}}
''')

w("application/support/ReviewCacheKeys.java", '''
package com.novaplay.module.governance.application.support;

import com.novaplay.common.constant.CacheKeyConstants;
import java.time.Duration;

public final class ReviewCacheKeys {
    private ReviewCacheKeys() {}
    private static final String PREFIX = CacheKeyConstants.GLOBAL_PREFIX + "review:";

    public static final Duration DETAIL_TTL = Duration.ofMinutes(15);
    public static final Duration LIST_TTL = Duration.ofMinutes(10);
    public static final Duration STATISTICS_TTL = Duration.ofMinutes(10);
    public static final Duration LIKE_TTL = Duration.ofMinutes(30);
    public static final Duration REPLY_TTL = Duration.ofMinutes(15);
    public static final Duration REPORT_TTL = Duration.ofHours(24);

    public static String detail(Long reviewId) { return PREFIX + "detail:" + reviewId; }
    public static String listCompanion(Long companionId, String sort, int page) {
        return PREFIX + "list:" + companionId + ":" + sort + ":" + page;
    }
    public static String listStudio(Long studioId, String sort, int page) {
        return PREFIX + "list:studio:" + studioId + ":" + sort + ":" + page;
    }
    public static String listUser(Long userId, int page) { return PREFIX + "list:user:" + userId + ":" + page; }
    public static String statistics(String targetType, Long targetId) {
        return PREFIX + "statistics:" + targetType + ":" + targetId;
    }
    public static String likeCount(Long reviewId) { return PREFIX + "like:" + reviewId; }
    public static String likeUser(Long userId) { return PREFIX + "like:user:" + userId; }
    public static String hot(Long companionId) { return PREFIX + "hot:" + companionId; }
    public static String reply(Long reviewId) { return PREFIX + "reply:" + reviewId; }
    public static String reportPending(Long reviewId) { return PREFIX + "report:pending:" + reviewId; }
}
''')

w("application/assembler/ReviewAssembler.java", '''
package com.novaplay.module.governance.application.assembler;

import com.novaplay.module.governance.api.dto.*;
import com.novaplay.module.governance.domain.model.*;
import java.util.List;
import java.util.stream.Collectors;

public final class ReviewAssembler {
    private ReviewAssembler() {}

    public static ReviewDetailDTO toDetailDTO(Review review, ReviewAppend append, ReviewReply reply) {
        ReviewDetailDTO dto = new ReviewDetailDTO();
        dto.setReviewId(review.getId());
        dto.setOrderId(review.getOrderId());
        dto.setUserId(review.getUserId());
        dto.setCompanionId(review.getCompanionId());
        dto.setStudioId(review.getStudioId());
        dto.setOverallScore(review.getOverallScore());
        dto.setContent(review.getContent());
        dto.setStatus(review.getStatus().name());
        dto.setIsAnonymous(review.isAnonymous());
        dto.setDimensions(review.getDimensions().stream().map(ReviewAssembler::toDimensionDTO).collect(Collectors.toList()));
        dto.setTags(review.getTags().stream().map(ReviewAssembler::toTagDTO).collect(Collectors.toList()));
        dto.setMedia(review.getMedia().stream().map(ReviewAssembler::toMediaDTO).collect(Collectors.toList()));
        if (append != null) dto.setAppend(toAppendDTO(append));
        if (reply != null) dto.setReply(toReplyDTO(reply));
        dto.setLikeCount(review.getLikeCount());
        dto.setImageCount(review.getImageCount());
        dto.setCreatedAt(review.getCreatedAt());
        dto.setAppendTime(review.getAppendTime());
        return dto;
    }

    public static ReviewListItemDTO toListItemDTO(Review review, boolean hasReply) {
        ReviewListItemDTO dto = new ReviewListItemDTO();
        dto.setReviewId(review.getId());
        dto.setOverallScore(review.getOverallScore());
        String content = review.getContent();
        if (content != null && content.length() > 100) content = content.substring(0, 100);
        dto.setContent(content);
        dto.setTags(review.getTags().stream().map(ReviewAssembler::toTagDTO).collect(Collectors.toList()));
        dto.setIsAnonymous(review.isAnonymous());
        dto.setLikeCount(review.getLikeCount());
        dto.setHasMedia(review.getImageCount() > 0);
        dto.setHasReply(hasReply);
        dto.setCreatedAt(review.getCreatedAt());
        return dto;
    }

    public static CompanionReviewStatsDTO toCompanionStatsDTO(ReviewStatistics stats) {
        CompanionReviewStatsDTO dto = new CompanionReviewStatsDTO();
        dto.setCompanionId(stats.getTargetId());
        dto.setAvgRating(stats.getAvgRating());
        dto.setReviewCount(stats.getReviewCount());
        dto.setGoodRate(stats.getGoodRate());
        dto.setDimensionAvgs(stats.getDimensionAvgs());
        dto.setLastReviewAt(stats.getLastReviewAt());
        return dto;
    }

    public static StudioReviewStatsDTO toStudioStatsDTO(ReviewStatistics stats) {
        StudioReviewStatsDTO dto = new StudioReviewStatsDTO();
        dto.setStudioId(stats.getTargetId());
        dto.setAvgRating(stats.getAvgRating());
        dto.setReviewCount(stats.getReviewCount());
        dto.setGoodRate(stats.getGoodRate());
        dto.setLastReviewAt(stats.getLastReviewAt());
        return dto;
    }

    public static ReviewDimensionDTO toDimensionDTO(ReviewDimension d) {
        ReviewDimensionDTO dto = new ReviewDimensionDTO();
        dto.setDimensionCode(d.getDimensionCode().name());
        dto.setScore(d.getScore());
        return dto;
    }

    public static ReviewTagDTO toTagDTO(ReviewTag t) {
        ReviewTagDTO dto = new ReviewTagDTO();
        dto.setTagCode(t.getTagCode());
        return dto;
    }

    public static ReviewMediaDTO toMediaDTO(ReviewMedia m) {
        ReviewMediaDTO dto = new ReviewMediaDTO();
        dto.setMediaType(m.getMediaType().name());
        dto.setOssFileId(m.getOssFileId());
        dto.setMediaUrl(m.getMediaUrl());
        dto.setThumbUrl(m.getThumbUrl());
        dto.setDurationSec(m.getDurationSec());
        dto.setSortOrder(m.getSortOrder());
        return dto;
    }

    public static ReviewAppendDTO toAppendDTO(ReviewAppend a) {
        ReviewAppendDTO dto = new ReviewAppendDTO();
        dto.setAppendId(a.getId());
        dto.setContent(a.getContent());
        dto.setAppendAt(a.getAppendAt());
        return dto;
    }

    public static ReviewReplyDTO toReplyDTO(ReviewReply r) {
        ReviewReplyDTO dto = new ReviewReplyDTO();
        dto.setReplyId(r.getId());
        dto.setCompanionId(r.getCompanionId());
        dto.setReplierId(r.getReplierId());
        dto.setReplyType(r.getReplyType().name());
        dto.setReplyStatus(r.getReplyStatus().name());
        dto.setContent(r.getContent());
        return dto;
    }

    public static List<ReviewDimension> toDimensions(List<CreateReviewCommand.DimensionItem> items) {
        if (items == null) return List.of();
        return items.stream().map(i -> ReviewDimension.builder()
                .dimensionCode(com.novaplay.module.governance.domain.enums.DimensionCode.valueOf(i.getDimensionCode()))
                .score(i.getScore()).build()).collect(Collectors.toList());
    }

    public static List<ReviewTag> toTags(List<String> tags) {
        if (tags == null) return List.of();
        return tags.stream().map(t -> ReviewTag.builder().tagCode(t).build()).collect(Collectors.toList());
    }

    public static List<ReviewMedia> toMedia(List<CreateReviewCommand.MediaItem> items) {
        if (items == null) return List.of();
        return items.stream().map(i -> ReviewMedia.builder()
                .mediaType(com.novaplay.module.governance.domain.enums.MediaType.valueOf(i.getMediaType()))
                .ossFileId(i.getOssFileId()).mediaUrl(i.getMediaUrl())
                .thumbUrl(i.getThumbUrl()).durationSec(i.getDurationSec())
                .sortOrder(i.getSortOrder() == null ? 0 : i.getSortOrder()).build()).collect(Collectors.toList());
    }
}
''')

print("Application layer done")
