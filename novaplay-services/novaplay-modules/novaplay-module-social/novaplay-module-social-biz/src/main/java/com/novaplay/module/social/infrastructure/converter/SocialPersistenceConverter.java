package com.novaplay.module.social.infrastructure.converter;

import com.novaplay.module.social.domain.enums.*;
import com.novaplay.module.social.domain.model.*;
import com.novaplay.module.social.domain.model.vo.*;
import com.novaplay.module.social.infrastructure.persistence.dataobject.*;
import java.util.ArrayList;
import java.util.List;

public final class SocialPersistenceConverter {
    private SocialPersistenceConverter() {}

    public static SocialPostDO toPostDO(Post p) {
        if (p == null) return null;
        SocialPostDO d = new SocialPostDO();
        d.setId(p.getId());
        d.setAuthorId(p.getAuthorId());
        d.setContent(p.getContent() == null ? null : p.getContent().getValue());
        d.setStatus(p.getStatus().name());
        d.setVisibility(p.getVisibility().name());
        d.setAuditStatus(p.getAuditStatus().name());
        d.setAuditTaskId(p.getAuditTaskId());
        d.setPublishedAt(p.getPublishedAt());
        if (p.getRelation() != null) {
            d.setGameId(p.getRelation().getGameId());
            d.setCompanionId(p.getRelation().getCompanionId());
            d.setStudioId(p.getRelation().getStudioId());
        }
        d.setCoverUrl(p.getCoverUrl());
        d.setLikeCount(p.getLikeCount());
        d.setCommentCount(p.getCommentCount());
        d.setFavoriteCount(p.getFavoriteCount());
        d.setShareCount(p.getShareCount());
        d.setViewCount(p.getViewCount());
        d.setIsDraft(p.isDraft() ? 1 : 0);
        d.setIpRegion(p.getIpRegion());
        d.setExtJson(p.getExtJson());
        d.setDeleted(p.isDeleted() ? 1 : 0);
        return d;
    }

    public static Post toPost(SocialPostDO d, List<PostMedia> media, List<PostTag> tags) {
        if (d == null) return null;
        return Post.builder()
                .id(d.getId()).authorId(d.getAuthorId())
                .content(d.getContent() == null ? null : ContentBody.of(d.getContent()))
                .status(PostStatus.from(d.getStatus()))
                .visibility(Visibility.from(d.getVisibility()))
                .auditStatus(AuditStatus.from(d.getAuditStatus()))
                .auditTaskId(d.getAuditTaskId()).publishedAt(d.getPublishedAt())
                .relation(PostRelation.of(d.getGameId(), d.getCompanionId(), d.getStudioId()))
                .coverUrl(d.getCoverUrl())
                .likeCount(nz(d.getLikeCount())).commentCount(nz(d.getCommentCount()))
                .favoriteCount(nz(d.getFavoriteCount())).shareCount(nz(d.getShareCount()))
                .viewCount(nz(d.getViewCount()))
                .draft(d.getIsDraft() != null && d.getIsDraft() == 1)
                .ipRegion(d.getIpRegion()).extJson(d.getExtJson())
                .deleted(d.getDeleted() != null && d.getDeleted() == 1)
                .media(media == null ? new ArrayList<>() : media)
                .tags(tags == null ? new ArrayList<>() : tags)
                .build();
    }

    public static SocialPostMediaDO toMediaDO(PostMedia m) {
        SocialPostMediaDO d = new SocialPostMediaDO();
        d.setId(m.getId()); d.setPostId(m.getPostId());
        d.setMediaType(m.getMediaType().name()); d.setOssFileId(m.getOssFileId());
        d.setMediaUrl(m.getMediaUrl()); d.setCoverUrl(m.getCoverUrl());
        d.setWidth(m.getWidth()); d.setHeight(m.getHeight()); d.setDurationMs(m.getDurationMs());
        d.setSortOrder(m.getSortOrder());
        d.setAuditStatus(m.getAuditStatus() == null ? AuditStatus.PENDING.name() : m.getAuditStatus().name());
        d.setDeleted(m.isDeleted() ? 1 : 0);
        return d;
    }

    public static PostMedia toMedia(SocialPostMediaDO d) {
        if (d == null) return null;
        return PostMedia.builder().id(d.getId()).postId(d.getPostId())
                .mediaType(MediaType.from(d.getMediaType())).ossFileId(d.getOssFileId())
                .mediaUrl(d.getMediaUrl()).coverUrl(d.getCoverUrl())
                .width(d.getWidth()).height(d.getHeight()).durationMs(d.getDurationMs())
                .sortOrder(d.getSortOrder() == null ? 0 : d.getSortOrder())
                .auditStatus(AuditStatus.from(d.getAuditStatus()))
                .deleted(d.getDeleted() != null && d.getDeleted() == 1).build();
    }

    public static SocialPostCommentDO toCommentDO(Comment c) {
        SocialPostCommentDO d = new SocialPostCommentDO();
        d.setId(c.getId()); d.setPostId(c.getPostId()); d.setUserId(c.getUserId());
        d.setContent(c.getContent().getValue()); d.setParentId(c.getParentId());
        d.setRootId(c.getRootId()); d.setReplyToUserId(c.getReplyToUserId());
        d.setStatus(c.getStatus().name()); d.setLikeCount(c.getLikeCount());
        d.setReplyCount(c.getReplyCount()); d.setIpRegion(c.getIpRegion());
        d.setDeleted(c.isDeleted() ? 1 : 0);
        return d;
    }

    public static Comment toComment(SocialPostCommentDO d) {
        if (d == null) return null;
        return Comment.builder().id(d.getId()).postId(d.getPostId()).userId(d.getUserId())
                .content(ContentBody.of(d.getContent())).parentId(d.getParentId()).rootId(d.getRootId())
                .replyToUserId(d.getReplyToUserId()).status(CommentStatus.from(d.getStatus()))
                .likeCount(nz(d.getLikeCount())).replyCount(nz(d.getReplyCount()))
                .ipRegion(d.getIpRegion()).deleted(d.getDeleted() != null && d.getDeleted() == 1).build();
    }

    public static SocialPostLikeDO toLikeDO(Like l) {
        SocialPostLikeDO d = new SocialPostLikeDO();
        d.setId(l.getId()); d.setUserId(l.getUserId());
        d.setTargetType(l.getTarget().getTargetType().name());
        d.setTargetId(l.getTarget().getTargetId());
        d.setStatus(l.isActive() ? 1 : 0);
        d.setDeleted(l.isDeleted() ? 1 : 0);
        return d;
    }

    public static Like toLike(SocialPostLikeDO d) {
        if (d == null) return null;
        return Like.builder().id(d.getId()).userId(d.getUserId())
                .target(TargetRef.of(d.getTargetType(), d.getTargetId()))
                .active(d.getStatus() != null && d.getStatus() == 1)
                .deleted(d.getDeleted() != null && d.getDeleted() == 1).build();
    }

    public static SocialFavoriteDO toFavoriteDO(Favorite f) {
        SocialFavoriteDO d = new SocialFavoriteDO();
        d.setId(f.getId()); d.setUserId(f.getUserId()); d.setPostId(f.getPostId());
        d.setFavoritedAt(f.getFavoritedAt()); d.setDeleted(f.isDeleted() ? 1 : 0);
        return d;
    }

    public static Favorite toFavorite(SocialFavoriteDO d) {
        if (d == null) return null;
        return Favorite.builder().id(d.getId()).userId(d.getUserId()).postId(d.getPostId())
                .favoritedAt(d.getFavoritedAt()).deleted(d.getDeleted() != null && d.getDeleted() == 1).build();
    }

    public static SocialFollowDO toFollowDO(Follow f) {
        SocialFollowDO d = new SocialFollowDO();
        d.setId(f.getId()); d.setFollowerId(f.getFollowerId());
        d.setFollowType(f.getTarget().getFollowType().name());
        d.setFollowTargetId(f.getTarget().getTargetId());
        d.setIsMutual(f.isMutual() ? 1 : 0); d.setFollowedAt(f.getFollowedAt());
        d.setDeleted(f.isDeleted() ? 1 : 0);
        return d;
    }

    public static Follow toFollow(SocialFollowDO d) {
        if (d == null) return null;
        return Follow.builder().id(d.getId()).followerId(d.getFollowerId())
                .target(FollowTarget.of(d.getFollowType(), d.getFollowTargetId()))
                .mutual(d.getIsMutual() != null && d.getIsMutual() == 1)
                .followedAt(d.getFollowedAt()).deleted(d.getDeleted() != null && d.getDeleted() == 1).build();
    }

    public static SocialTopicDO toTopicDO(Topic t) {
        SocialTopicDO d = new SocialTopicDO();
        d.setId(t.getId()); d.setTopicCode(t.getTopicCode()); d.setName(t.getName());
        d.setDescription(t.getDescription()); d.setCoverUrl(t.getCoverUrl());
        d.setStatus(t.getStatus().name()); d.setHotFlag(t.isHotFlag() ? 1 : 0);
        d.setSortOrder(t.getSortOrder().getValue()); d.setPostCount(t.getPostCount());
        d.setHeatScore(t.getHeatScore()); d.setDeleted(t.isDeleted() ? 1 : 0);
        return d;
    }

    public static Topic toTopic(SocialTopicDO d) {
        if (d == null) return null;
        return Topic.builder().id(d.getId()).topicCode(d.getTopicCode()).name(d.getName())
                .description(d.getDescription()).coverUrl(d.getCoverUrl())
                .status(TopicStatus.from(d.getStatus()))
                .hotFlag(d.getHotFlag() != null && d.getHotFlag() == 1)
                .sortOrder(SortOrder.of(d.getSortOrder()))
                .postCount(nz(d.getPostCount())).heatScore(nz(d.getHeatScore()))
                .deleted(d.getDeleted() != null && d.getDeleted() == 1).build();
    }

    public static SocialFeedProjectionDO toFeedDO(FeedItem f) {
        SocialFeedProjectionDO d = new SocialFeedProjectionDO();
        d.setId(f.getId()); d.setFeedType(f.getFeedType().name()); d.setOwnerId(f.getOwnerId());
        d.setPostId(f.getPostId()); d.setAuthorId(f.getAuthorId()); d.setScore(f.getScore());
        d.setPublishedAt(f.getPublishedAt()); d.setExtJson(f.getExtJson());
        d.setDeleted(f.isDeleted() ? 1 : 0);
        return d;
    }

    public static FeedItem toFeed(SocialFeedProjectionDO d) {
        if (d == null) return null;
        return FeedItem.builder().id(d.getId()).feedType(FeedType.from(d.getFeedType()))
                .ownerId(d.getOwnerId()).postId(d.getPostId()).authorId(d.getAuthorId())
                .score(nz(d.getScore())).publishedAt(d.getPublishedAt()).extJson(d.getExtJson())
                .deleted(d.getDeleted() != null && d.getDeleted() == 1).build();
    }

    public static SocialOutboxEventDO toOutboxDO(SocialOutboxEvent e) {
        SocialOutboxEventDO d = new SocialOutboxEventDO();
        d.setId(e.getId()); d.setEventId(e.getEventId()); d.setEventType(e.getEventType());
        d.setRoutingKey(e.getRoutingKey()); d.setPayloadJson(e.getPayloadJson());
        d.setStatus(e.getStatus().name()); d.setRetryCount(e.getRetryCount());
        d.setNextRetryAt(e.getNextRetryAt()); d.setSentAt(e.getSentAt()); d.setLastError(e.getLastError());
        return d;
    }

    public static SocialOutboxEvent toOutbox(SocialOutboxEventDO d) {
        if (d == null) return null;
        return SocialOutboxEvent.builder().id(d.getId()).eventId(d.getEventId()).eventType(d.getEventType())
                .routingKey(d.getRoutingKey()).payloadJson(d.getPayloadJson())
                .status(OutboxStatus.from(d.getStatus()))
                .retryCount(d.getRetryCount() == null ? 0 : d.getRetryCount())
                .nextRetryAt(d.getNextRetryAt()).sentAt(d.getSentAt()).lastError(d.getLastError()).build();
    }

    private static long nz(Long v) { return v == null ? 0L : v; }
}
