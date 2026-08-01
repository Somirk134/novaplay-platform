package com.novaplay.module.social.application.assembler;

import com.novaplay.module.social.api.dto.*;
import com.novaplay.module.social.domain.model.*;
import java.util.List;
import java.util.stream.Collectors;

public final class SocialAssembler {
    private SocialAssembler() {}

    public static PostDTO toPostDTO(Post post) {
        if (post == null) return null;
        PostDTO dto = new PostDTO();
        dto.setPostId(post.getId()); dto.setAuthorId(post.getAuthorId());
        dto.setContent(post.getContent() == null ? null : post.getContent().getValue());
        dto.setStatus(post.getStatus().name()); dto.setVisibility(post.getVisibility().name());
        dto.setAuditStatus(post.getAuditStatus().name());
        dto.setMedia(post.getMedia() == null ? List.of() : post.getMedia().stream().map(SocialAssembler::toMediaDTO).toList());
        dto.setTopicIds(post.getTags() == null ? List.of() : post.getTags().stream().map(PostTag::getTopicId).toList());
        if (post.getRelation() != null) {
            dto.setGameId(post.getRelation().getGameId());
            dto.setCompanionId(post.getRelation().getCompanionId());
            dto.setStudioId(post.getRelation().getStudioId());
        }
        dto.setLikeCount(post.getLikeCount()); dto.setCommentCount(post.getCommentCount());
        dto.setFavoriteCount(post.getFavoriteCount()); dto.setShareCount(post.getShareCount());
        dto.setViewCount(post.getViewCount()); dto.setCoverUrl(post.getCoverUrl());
        dto.setPublishedAt(post.getPublishedAt());
        return dto;
    }

    public static PostSummaryDTO toSummary(Post post) {
        if (post == null) return null;
        PostSummaryDTO dto = new PostSummaryDTO();
        dto.setPostId(post.getId()); dto.setAuthorId(post.getAuthorId());
        dto.setContent(post.getContent() == null ? null : post.getContent().getValue());
        dto.setStatus(post.getStatus().name()); dto.setVisibility(post.getVisibility().name());
        dto.setCoverUrl(post.getCoverUrl()); dto.setLikeCount(post.getLikeCount());
        dto.setCommentCount(post.getCommentCount()); dto.setFavoriteCount(post.getFavoriteCount());
        dto.setPublishedAt(post.getPublishedAt());
        return dto;
    }

    public static PostMediaDTO toMediaDTO(PostMedia m) {
        PostMediaDTO dto = new PostMediaDTO();
        dto.setMediaId(m.getId()); dto.setMediaType(m.getMediaType().name());
        dto.setOssFileId(m.getOssFileId()); dto.setMediaUrl(m.getMediaUrl());
        dto.setCoverUrl(m.getCoverUrl()); dto.setWidth(m.getWidth()); dto.setHeight(m.getHeight());
        dto.setDurationMs(m.getDurationMs()); dto.setSortOrder(m.getSortOrder());
        return dto;
    }

    public static CommentDTO toCommentDTO(Comment c) {
        CommentDTO dto = new CommentDTO();
        dto.setCommentId(c.getId()); dto.setPostId(c.getPostId()); dto.setUserId(c.getUserId());
        dto.setContent(c.getContent().getValue()); dto.setParentId(c.getParentId());
        dto.setRootId(c.getRootId()); dto.setReplyToUserId(c.getReplyToUserId());
        dto.setReplyCount(c.getReplyCount()); dto.setLikeCount(c.getLikeCount());
        dto.setStatus(c.getStatus().name());
        return dto;
    }

    public static FeedItemDTO toFeedDTO(FeedItem f) {
        FeedItemDTO dto = new FeedItemDTO();
        dto.setFeedType(f.getFeedType().name()); dto.setOwnerId(f.getOwnerId());
        dto.setPostId(f.getPostId()); dto.setAuthorId(f.getAuthorId());
        dto.setScore(f.getScore()); dto.setPublishedAt(f.getPublishedAt());
        return dto;
    }

    public static TopicDTO toTopicDTO(Topic t) {
        TopicDTO dto = new TopicDTO();
        dto.setTopicId(t.getId()); dto.setTopicCode(t.getTopicCode()); dto.setName(t.getName());
        dto.setDescription(t.getDescription()); dto.setCoverUrl(t.getCoverUrl());
        dto.setStatus(t.getStatus().name()); dto.setHotFlag(t.isHotFlag());
        dto.setSortOrder(t.getSortOrder().getValue()); dto.setPostCount(t.getPostCount());
        dto.setHeatScore(t.getHeatScore());
        return dto;
    }

    public static FollowUserDTO toFollowerDTO(Follow f) {
        FollowUserDTO dto = new FollowUserDTO();
        dto.setFollowerId(f.getFollowerId());
        dto.setFollowType(f.getTarget().getFollowType().name());
        dto.setFollowTargetId(f.getTarget().getTargetId());
        dto.setIsMutual(f.isMutual()); dto.setFollowedAt(f.getFollowedAt());
        return dto;
    }

    public static FollowTargetDTO toFollowingDTO(Follow f) {
        FollowTargetDTO dto = new FollowTargetDTO();
        dto.setFollowerId(f.getFollowerId());
        dto.setFollowType(f.getTarget().getFollowType().name());
        dto.setFollowTargetId(f.getTarget().getTargetId());
        dto.setIsMutual(f.isMutual()); dto.setFollowedAt(f.getFollowedAt());
        return dto;
    }

    public static List<PostMedia> toMedia(List<PostMediaDTO> media) {
        if (media == null) return List.of();
        return media.stream().map(m -> PostMedia.builder()
                .mediaType(com.novaplay.module.social.domain.enums.MediaType.from(m.getMediaType()))
                .ossFileId(m.getOssFileId()).mediaUrl(m.getMediaUrl()).coverUrl(m.getCoverUrl())
                .width(m.getWidth()).height(m.getHeight()).durationMs(m.getDurationMs())
                .sortOrder(m.getSortOrder() == null ? 0 : m.getSortOrder())
                .auditStatus(com.novaplay.module.social.domain.enums.AuditStatus.PENDING)
                .deleted(false).build()).collect(Collectors.toList());
    }
}
