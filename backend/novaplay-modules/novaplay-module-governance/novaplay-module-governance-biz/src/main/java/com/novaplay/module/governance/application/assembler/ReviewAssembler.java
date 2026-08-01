package com.novaplay.module.governance.application.assembler;

import com.novaplay.module.governance.api.dto.*;
import com.novaplay.module.governance.application.command.CreateReviewCommand;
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
