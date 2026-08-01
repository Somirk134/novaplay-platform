#!/usr/bin/env python3
"""Generate Social application, cache, MQ, config, controllers."""
from pathlib import Path

BIZ = Path(r"E:\code\NovaPlay\novaplay-services\novaplay-modules\novaplay-module-social\novaplay-module-social-biz\src\main\java\com\novaplay\module\social")

def w(rel, content):
    p = BIZ / rel
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(content.strip() + "\n", encoding="utf-8")
    print(rel)

w("application/support/SocialCacheKeys.java", """
package com.novaplay.module.social.application.support;

import java.time.Duration;

public final class SocialCacheKeys {
    private SocialCacheKeys() {}
    public static final Duration POST_TTL = Duration.ofMinutes(15);
    public static final Duration COMMENT_TTL = Duration.ofMinutes(10);
    public static final Duration FEED_TTL = Duration.ofMinutes(5);
    public static final Duration FAVORITE_TTL = Duration.ofMinutes(15);
    public static final Duration FOLLOW_TTL = Duration.ofMinutes(30);
    public static final Duration TOPIC_TTL = Duration.ofMinutes(10);
    public static final Duration STATISTICS_TTL = Duration.ofMinutes(10);
    public static final Duration MQ_IDEMPOTENT_TTL = Duration.ofHours(24);

    public static String post(Long postId) { return "social:post:" + postId; }
    public static String comment(Long postId) { return "social:comment:" + postId; }
    public static String feed(String feedType, Long ownerId) { return "social:feed:" + feedType + ":" + ownerId; }
    public static String favorite(Long userId) { return "social:favorite:" + userId; }
    public static String follow(String followType, Long targetId) { return "social:follow:" + followType + ":" + targetId; }
    public static String topic(Long topicId) { return "social:topic:" + topicId; }
    public static String topicHot() { return "social:topic:hot"; }
    public static String statistics(String dim, String id) { return "social:statistics:" + dim + ":" + id; }
    public static String mqIdempotent(String eventId) { return "social:mq:idempotent:" + eventId; }
}
""")

w("application/assembler/SocialAssembler.java", """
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
""")

w("application/service/OutboxApplicationService.java", """
package com.novaplay.module.social.application.service;

import cn.hutool.json.JSONUtil;
import com.novaplay.module.social.domain.enums.OutboxStatus;
import com.novaplay.module.social.domain.model.SocialOutboxEvent;
import com.novaplay.module.social.domain.repository.OutboxRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class OutboxApplicationService {
    private final OutboxRepository outboxRepository;

    @Transactional(rollbackFor = Exception.class)
    public void enqueue(String eventType, String routingKey, Map<String, Object> payload) {
        SocialOutboxEvent event = SocialOutboxEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType(eventType)
                .routingKey(routingKey)
                .payloadJson(JSONUtil.toJsonStr(payload))
                .status(OutboxStatus.PENDING)
                .retryCount(0)
                .nextRetryAt(LocalDateTime.now())
                .build();
        outboxRepository.save(event);
    }
}
""")

# Main SocialApplicationService - core write operations
w("application/service/SocialApplicationService.java", """
package com.novaplay.module.social.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.social.api.dto.*;
import com.novaplay.module.social.api.event.SocialEventTopics;
import com.novaplay.module.social.application.assembler.SocialAssembler;
import com.novaplay.module.social.domain.enums.SocialErrorCode;
import com.novaplay.module.social.domain.enums.TargetType;
import com.novaplay.module.social.domain.event.*;
import com.novaplay.module.social.domain.gateway.GovernanceReportGateway;
import com.novaplay.module.social.domain.gateway.SocialCacheGateway;
import com.novaplay.module.social.domain.model.*;
import com.novaplay.module.social.domain.repository.*;
import com.novaplay.module.social.domain.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class SocialApplicationService {
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final LikeRepository likeRepository;
    private final FavoriteRepository favoriteRepository;
    private final FollowRepository followRepository;
    private final PostDomainService postDomainService;
    private final CommentDomainService commentDomainService;
    private final SocialCacheGateway cacheGateway;
    private final OutboxApplicationService outboxService;
    private final DomainEventPublisher eventPublisher;
    private final GovernanceReportGateway governanceReportGateway;

    @Transactional(rollbackFor = Exception.class)
    public Long createPost(CreatePostCommand cmd) {
        Post post = PostFactory.create(cmd.getAuthorId(), cmd.getContent(), cmd.getVisibility(),
                cmd.getGameId(), cmd.getCompanionId(), cmd.getStudioId(),
                SocialAssembler.toMedia(cmd.getMedia()), cmd.getTopicIds(),
                Boolean.TRUE.equals(cmd.getSubmitAudit()));
        post = postRepository.save(post);
        eventPublisher.publish(new PostCreatedDomainEvent(post.getId(), post.getAuthorId()));
        Map<String, Object> payload = basePostPayload(post);
        outboxService.enqueue("PostCreated", SocialEventTopics.POST_CREATED, payload);
        cacheGateway.evictPost(post.getId());
        return post.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void updatePost(UpdatePostCommand cmd) {
        Post post = postDomainService.require(cmd.getPostId());
        if (cmd.getOperatorId() != null && !cmd.getOperatorId().equals(post.getAuthorId())) {
            throw new BusinessException(SocialErrorCode.PERMISSION_DENIED);
        }
        post.update(cmd.getContent() == null ? null : com.novaplay.module.social.domain.model.vo.ContentBody.of(cmd.getContent()),
                cmd.getVisibility() == null ? null : com.novaplay.module.social.domain.enums.Visibility.from(cmd.getVisibility()),
                PostRelation.of(cmd.getGameId(), cmd.getCompanionId(), cmd.getStudioId()), null);
        if (cmd.getMedia() != null) post.attachMedia(SocialAssembler.toMedia(cmd.getMedia()));
        if (cmd.getTopicIds() != null) post.bindTopics(cmd.getTopicIds());
        postRepository.update(post);
        eventPublisher.publish(new PostUpdatedDomainEvent(post.getId()));
        Map<String, Object> payload = basePostPayload(post);
        payload.put("changeType", "UPDATE");
        outboxService.enqueue("PostUpdated", SocialEventTopics.POST_UPDATED, payload);
        cacheGateway.evictPost(post.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void publishPost(PublishPostCommand cmd) {
        Post post = postDomainService.require(cmd.getPostId());
        post.publish(LocalDateTime.now());
        postRepository.update(post);
        eventPublisher.publish(new PostPublishedDomainEvent(post.getId(), post.getAuthorId()));
        Map<String, Object> payload = basePostPayload(post);
        payload.put("publishedAt", post.getPublishedAt());
        outboxService.enqueue("PostPublished", SocialEventTopics.POST_PUBLISHED, payload);
        cacheGateway.evictPost(post.getId());
        cacheGateway.evictFeed("LATEST", 0L);
        cacheGateway.evictFeed("HOT", 0L);
        cacheGateway.evictFeed("MY", post.getAuthorId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void deletePost(DeletePostCommand cmd) {
        Post post = postDomainService.require(cmd.getPostId());
        post.delete();
        postRepository.update(post);
        eventPublisher.publish(new PostDeletedDomainEvent(post.getId(), post.getAuthorId()));
        outboxService.enqueue("PostDeleted", SocialEventTopics.POST_DELETED, basePostPayload(post));
        cacheGateway.evictPost(post.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void hidePost(HidePostCommand cmd) {
        Post post = postDomainService.require(cmd.getPostId());
        post.hide();
        postRepository.update(post);
        eventPublisher.publish(new PostUpdatedDomainEvent(post.getId()));
        Map<String, Object> payload = basePostPayload(post);
        payload.put("changeType", "HIDE");
        outboxService.enqueue("PostUpdated", SocialEventTopics.POST_UPDATED, payload);
        cacheGateway.evictPost(post.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public Long createComment(CreateCommentCommand cmd) {
        postDomainService.require(cmd.getPostId());
        Long rootId = null;
        if (cmd.getParentId() != null) {
            Comment parent = commentDomainService.require(cmd.getParentId());
            rootId = parent.getRootId() == null ? parent.getId() : parent.getRootId();
            parent.increaseReply();
            commentRepository.update(parent);
        }
        Comment comment = CommentFactory.create(cmd.getPostId(), cmd.getUserId(), cmd.getContent(),
                cmd.getParentId(), rootId, cmd.getReplyToUserId());
        comment = commentRepository.save(comment);
        Post post = postDomainService.require(cmd.getPostId());
        post.increaseComment();
        postRepository.update(post);
        eventPublisher.publish(new CommentCreatedDomainEvent(comment.getId(), comment.getPostId(), comment.getUserId()));
        Map<String, Object> payload = new HashMap<>();
        payload.put("commentId", comment.getId()); payload.put("postId", comment.getPostId());
        payload.put("userId", comment.getUserId()); payload.put("timestamp", LocalDateTime.now());
        outboxService.enqueue("CommentCreated", SocialEventTopics.COMMENT_CREATED, payload);
        cacheGateway.evictComment(cmd.getPostId());
        cacheGateway.evictPost(cmd.getPostId());
        return comment.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(DeleteCommentCommand cmd) {
        Comment comment = commentDomainService.require(cmd.getCommentId());
        comment.delete();
        commentRepository.update(comment);
        Post post = postDomainService.require(comment.getPostId());
        post.decreaseComment();
        postRepository.update(post);
        eventPublisher.publish(new CommentDeletedDomainEvent(comment.getId(), comment.getPostId()));
        Map<String, Object> payload = new HashMap<>();
        payload.put("commentId", comment.getId()); payload.put("postId", comment.getPostId());
        payload.put("timestamp", LocalDateTime.now());
        outboxService.enqueue("CommentDeleted", SocialEventTopics.COMMENT_DELETED, payload);
        cacheGateway.evictComment(comment.getPostId());
        cacheGateway.evictPost(comment.getPostId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void like(LikeCommand cmd) {
        likeRepository.findByUserAndTarget(cmd.getUserId(), cmd.getTargetType(), cmd.getTargetId()).ifPresentOrElse(existing -> {
            if (existing.isActive()) throw new BusinessException(SocialErrorCode.ALREADY_LIKED);
            existing.like();
            likeRepository.update(existing);
            bumpLikeCount(cmd.getTargetType(), cmd.getTargetId(), true);
            publishLike(cmd, true);
        }, () -> {
            Like like = LikeFactory.create(cmd.getUserId(), cmd.getTargetType(), cmd.getTargetId());
            likeRepository.save(like);
            bumpLikeCount(cmd.getTargetType(), cmd.getTargetId(), true);
            publishLike(cmd, true);
        });
    }

    @Transactional(rollbackFor = Exception.class)
    public void unlike(UnlikeCommand cmd) {
        Like like = likeRepository.findByUserAndTarget(cmd.getUserId(), cmd.getTargetType(), cmd.getTargetId())
                .orElseThrow(() -> new BusinessException(SocialErrorCode.LIKE_NOT_FOUND));
        like.unlike();
        likeRepository.update(like);
        bumpLikeCount(cmd.getTargetType(), cmd.getTargetId(), false);
        publishLike(new LikeCommand() {{ setUserId(cmd.getUserId()); setTargetType(cmd.getTargetType()); setTargetId(cmd.getTargetId()); }}, false);
    }

    @Transactional(rollbackFor = Exception.class)
    public void favorite(FavoritePostCommand cmd) {
        postDomainService.require(cmd.getPostId());
        favoriteRepository.findByUserAndPost(cmd.getUserId(), cmd.getPostId()).ifPresentOrElse(existing -> {
            if (!existing.isDeleted()) throw new BusinessException(SocialErrorCode.ALREADY_FAVORITED);
            existing.restore(LocalDateTime.now());
            favoriteRepository.update(existing);
        }, () -> favoriteRepository.save(FavoriteFactory.create(cmd.getUserId(), cmd.getPostId(), LocalDateTime.now())));
        Post post = postDomainService.require(cmd.getPostId());
        post.increaseFavorite();
        postRepository.update(post);
        publishFavorite(cmd.getUserId(), cmd.getPostId(), true);
        cacheGateway.evictFavorite(cmd.getUserId());
        cacheGateway.evictPost(cmd.getPostId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void cancelFavorite(UnfavoritePostCommand cmd) {
        Favorite fav = favoriteRepository.findByUserAndPost(cmd.getUserId(), cmd.getPostId())
                .orElseThrow(() -> new BusinessException(SocialErrorCode.FAVORITE_NOT_FOUND));
        fav.cancel();
        favoriteRepository.update(fav);
        Post post = postDomainService.require(cmd.getPostId());
        post.decreaseFavorite();
        postRepository.update(post);
        publishFavorite(cmd.getUserId(), cmd.getPostId(), false);
        cacheGateway.evictFavorite(cmd.getUserId());
        cacheGateway.evictPost(cmd.getPostId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void follow(FollowCommand cmd) {
        followRepository.findPair(cmd.getFollowerId(), cmd.getFollowType(), cmd.getFollowTargetId()).ifPresentOrElse(existing -> {
            if (!existing.isDeleted()) throw new BusinessException(SocialErrorCode.ALREADY_FOLLOWING);
            existing.restore(LocalDateTime.now());
            followRepository.update(existing);
            publishFollow(existing, true);
        }, () -> {
            Follow follow = FollowFactory.create(cmd.getFollowerId(), cmd.getFollowType(), cmd.getFollowTargetId(), LocalDateTime.now());
            follow = followRepository.save(follow);
            publishFollow(follow, true);
        });
        cacheGateway.evictFollow(cmd.getFollowType(), cmd.getFollowTargetId());
        cacheGateway.evictFeed("FOLLOWING", cmd.getFollowerId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void unfollow(UnfollowCommand cmd) {
        Follow follow = followRepository.findPair(cmd.getFollowerId(), cmd.getFollowType(), cmd.getFollowTargetId())
                .orElseThrow(() -> new BusinessException(SocialErrorCode.FOLLOW_NOT_FOUND));
        follow.unfollow();
        followRepository.update(follow);
        publishFollow(follow, false);
        cacheGateway.evictFollow(cmd.getFollowType(), cmd.getFollowTargetId());
        cacheGateway.evictFeed("FOLLOWING", cmd.getFollowerId());
    }

    public Long reportPost(ReportPostCommand cmd) {
        postDomainService.require(cmd.getPostId());
        return governanceReportGateway.report("POST", cmd.getPostId(), cmd.getReporterId(),
                cmd.getReportType(), cmd.getEvidenceOssFileIds());
    }

    public Long reportComment(ReportCommentCommand cmd) {
        commentDomainService.require(cmd.getCommentId());
        return governanceReportGateway.report("COMMENT", cmd.getCommentId(), cmd.getReporterId(),
                cmd.getReportType(), cmd.getEvidenceOssFileIds());
    }

    private void bumpLikeCount(String targetType, Long targetId, boolean up) {
        if (TargetType.POST.name().equals(targetType)) {
            Post post = postDomainService.require(targetId);
            if (up) post.increaseLike(); else post.decreaseLike();
            postRepository.update(post);
            cacheGateway.evictPost(targetId);
        } else {
            Comment comment = commentDomainService.require(targetId);
            if (up) comment.increaseLike(); else comment.decreaseLike();
            commentRepository.update(comment);
            cacheGateway.evictComment(comment.getPostId());
        }
    }

    private void publishLike(LikeCommand cmd, boolean liked) {
        long count = likeRepository.countByTarget(cmd.getTargetType(), cmd.getTargetId());
        eventPublisher.publish(new LikeChangedDomainEvent(cmd.getTargetType(), cmd.getTargetId(), cmd.getUserId(), liked, count));
        Map<String, Object> payload = new HashMap<>();
        payload.put("targetType", cmd.getTargetType()); payload.put("targetId", cmd.getTargetId());
        payload.put("userId", cmd.getUserId()); payload.put("liked", liked); payload.put("likeCount", count);
        payload.put("timestamp", LocalDateTime.now());
        outboxService.enqueue("LikeChanged", SocialEventTopics.LIKE_CHANGED, payload);
    }

    private void publishFavorite(Long userId, Long postId, boolean favorited) {
        eventPublisher.publish(new FavoriteChangedDomainEvent(userId, postId, favorited));
        Map<String, Object> payload = new HashMap<>();
        payload.put("userId", userId); payload.put("postId", postId); payload.put("favorited", favorited);
        payload.put("timestamp", LocalDateTime.now());
        outboxService.enqueue("FavoriteChanged", SocialEventTopics.FAVORITE_CHANGED, payload);
    }

    private void publishFollow(Follow follow, boolean followed) {
        eventPublisher.publish(new FollowChangedDomainEvent(follow.getFollowerId(),
                follow.getTarget().getFollowType().name(), follow.getTarget().getTargetId(), followed, follow.isMutual()));
        Map<String, Object> payload = new HashMap<>();
        payload.put("followerId", follow.getFollowerId());
        payload.put("followType", follow.getTarget().getFollowType().name());
        payload.put("followTargetId", follow.getTarget().getTargetId());
        payload.put("followed", followed); payload.put("isMutual", follow.isMutual());
        payload.put("timestamp", LocalDateTime.now());
        outboxService.enqueue("FollowChanged", SocialEventTopics.FOLLOW_CHANGED, payload);
    }

    private Map<String, Object> basePostPayload(Post post) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("postId", post.getId());
        payload.put("authorId", post.getAuthorId());
        payload.put("status", post.getStatus().name());
        payload.put("timestamp", LocalDateTime.now());
        return payload;
    }
}
""")

w("application/service/TopicApplicationService.java", """
package com.novaplay.module.social.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.social.api.dto.*;
import com.novaplay.module.social.api.event.SocialEventTopics;
import com.novaplay.module.social.domain.enums.SocialErrorCode;
import com.novaplay.module.social.domain.event.TopicChangedDomainEvent;
import com.novaplay.module.social.domain.gateway.SocialCacheGateway;
import com.novaplay.module.social.domain.model.Topic;
import com.novaplay.module.social.domain.model.TopicFactory;
import com.novaplay.module.social.domain.model.vo.SortOrder;
import com.novaplay.module.social.domain.repository.TopicRepository;
import com.novaplay.module.social.domain.service.TopicDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class TopicApplicationService {
    private final TopicRepository topicRepository;
    private final TopicDomainService topicDomainService;
    private final SocialCacheGateway cacheGateway;
    private final OutboxApplicationService outboxService;
    private final DomainEventPublisher eventPublisher;

    @Transactional(rollbackFor = Exception.class)
    public Long create(CreateTopicCommand cmd) {
        if (topicRepository.existsByCode(cmd.getTopicCode())) {
            throw new BusinessException(SocialErrorCode.DUPLICATE_TOPIC_CODE);
        }
        Topic topic = TopicFactory.create(cmd.getTopicCode(), cmd.getName(), cmd.getDescription(),
                cmd.getCoverUrl(), cmd.getSortOrder());
        topic = topicRepository.save(topic);
        publish(topic);
        return topic.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(UpdateTopicCommand cmd) {
        Topic topic = topicDomainService.require(cmd.getTopicId());
        topic.update(cmd.getName(), cmd.getDescription(), cmd.getCoverUrl(),
                cmd.getSortOrder() == null ? null : SortOrder.of(cmd.getSortOrder()));
        topicRepository.update(topic);
        publish(topic);
    }

    @Transactional(rollbackFor = Exception.class)
    public void enable(EnableTopicCommand cmd) { online(new OnlineTopicCommand() {{ setTopicId(cmd.getTopicId()); }}); }

    @Transactional(rollbackFor = Exception.class)
    public void disable(DisableTopicCommand cmd) { offline(new OfflineTopicCommand() {{ setTopicId(cmd.getTopicId()); }}); }

    @Transactional(rollbackFor = Exception.class)
    public void online(OnlineTopicCommand cmd) {
        Topic topic = topicDomainService.require(cmd.getTopicId());
        topic.online();
        topicRepository.update(topic);
        publish(topic);
    }

    @Transactional(rollbackFor = Exception.class)
    public void offline(OfflineTopicCommand cmd) {
        Topic topic = topicDomainService.require(cmd.getTopicId());
        topic.offline();
        topicRepository.update(topic);
        publish(topic);
    }

    @Transactional(rollbackFor = Exception.class)
    public void markHot(MarkTopicHotCommand cmd) {
        Topic topic = topicDomainService.require(cmd.getTopicId());
        topic.markHot(Boolean.TRUE.equals(cmd.getHotFlag()),
                cmd.getSortOrder() == null ? null : SortOrder.of(cmd.getSortOrder()));
        topicRepository.update(topic);
        publish(topic);
    }

    private void publish(Topic topic) {
        eventPublisher.publish(new TopicChangedDomainEvent(topic.getId(), topic.getStatus().name(), topic.isHotFlag()));
        Map<String, Object> payload = new HashMap<>();
        payload.put("topicId", topic.getId()); payload.put("status", topic.getStatus().name());
        payload.put("hotFlag", topic.isHotFlag()); payload.put("timestamp", LocalDateTime.now());
        outboxService.enqueue("TopicChanged", SocialEventTopics.TOPIC_CHANGED, payload);
        cacheGateway.evictTopic(topic.getId());
        cacheGateway.evictTopicHot();
    }
}
""")

w("application/service/FeedApplicationService.java", """
package com.novaplay.module.social.application.service;

import com.novaplay.module.social.api.dto.CursorPageDTO;
import com.novaplay.module.social.api.dto.GetFeedQuery;
import com.novaplay.module.social.api.event.SocialEventTopics;
import com.novaplay.module.social.application.assembler.SocialAssembler;
import com.novaplay.module.social.domain.enums.FeedType;
import com.novaplay.module.social.domain.gateway.SocialCacheGateway;
import com.novaplay.module.social.domain.model.FeedItem;
import com.novaplay.module.social.domain.model.Post;
import com.novaplay.module.social.domain.repository.FeedProjectionRepository;
import com.novaplay.module.social.domain.repository.FollowRepository;
import com.novaplay.module.social.domain.repository.PostRepository;
import com.novaplay.module.social.domain.service.PostSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Feed projection writer — only invoked by MQ consumers, not business write APIs.
 */
@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class FeedApplicationService {
    private final FeedProjectionRepository feedProjectionRepository;
    private final PostRepository postRepository;
    private final FollowRepository followRepository;
    private final SocialCacheGateway cacheGateway;
    private final OutboxApplicationService outboxService;

    public CursorPageDTO query(GetFeedQuery query) {
        String feedType = query.getFeedType() == null ? FeedType.LATEST.name() : query.getFeedType();
        Long ownerId = query.getOwnerId() == null ? 0L : query.getOwnerId();
        int size = query.getSize() == null ? 20 : Math.min(query.getSize(), 50);
        Long cursor = query.getCursor() == null || query.getCursor().isBlank() ? null : Long.parseLong(query.getCursor());
        List<FeedItem> items = feedProjectionRepository.findFeed(feedType, ownerId, cursor, size + 1);
        boolean hasMore = items.size() > size;
        if (hasMore) items = items.subList(0, size);
        CursorPageDTO page = new CursorPageDTO();
        page.setItems(items.stream().map(SocialAssembler::toFeedDTO).toList());
        page.setHasMore(hasMore);
        if (!items.isEmpty()) page.setNextCursor(String.valueOf(items.get(items.size() - 1).getScore()));
        return page;
    }

    @Transactional(rollbackFor = Exception.class)
    public void projectPostPublished(Long postId) {
        Post post = postRepository.findById(postId).orElse(null);
        if (!PostSpecification.canEnterFeed(post)) return;
        long score = post.getPublishedAt() == null ? System.currentTimeMillis()
                : post.getPublishedAt().atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
        upsert(FeedType.LATEST, 0L, post, score);
        upsert(FeedType.HOT, 0L, post, score + post.getLikeCount() * 1000 + post.getCommentCount() * 500);
        upsert(FeedType.MY, post.getAuthorId(), post, score);
        // FOLLOWING: project for followers of author (USER follow type)
        followRepository.findFollowers("USER", post.getAuthorId(), 0, 500).forEach(f ->
                upsert(FeedType.FOLLOWING, f.getFollowerId(), post, score));
        notifyFeed(FeedType.LATEST, 0L);
    }

    @Transactional(rollbackFor = Exception.class)
    public void projectPostDeleted(Long postId) {
        feedProjectionRepository.deleteByPost(postId);
        cacheGateway.evictFeed(FeedType.LATEST.name(), 0L);
        cacheGateway.evictFeed(FeedType.HOT.name(), 0L);
    }

    private void upsert(FeedType type, Long ownerId, Post post, long score) {
        feedProjectionRepository.upsert(FeedItem.of(type, ownerId, post.getId(), post.getAuthorId(), score, post.getPublishedAt()));
        cacheGateway.evictFeed(type.name(), ownerId);
    }

    private void notifyFeed(FeedType type, Long ownerId) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("feedType", type.name()); payload.put("ownerId", ownerId);
        payload.put("timestamp", LocalDateTime.now());
        outboxService.enqueue("FeedChanged", SocialEventTopics.FEED_CHANGED, payload);
    }
}
""")

w("application/service/SocialQueryApplicationService.java", """
package com.novaplay.module.social.application.service;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.module.social.api.dto.*;
import com.novaplay.module.social.application.assembler.SocialAssembler;
import com.novaplay.module.social.domain.enums.FeedType;
import com.novaplay.module.social.domain.model.*;
import com.novaplay.module.social.domain.repository.*;
import com.novaplay.module.social.domain.service.PostDomainService;
import com.novaplay.module.social.domain.service.TopicDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class SocialQueryApplicationService {
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final LikeRepository likeRepository;
    private final FavoriteRepository favoriteRepository;
    private final FollowRepository followRepository;
    private final TopicRepository topicRepository;
    private final TopicRelationRepository topicRelationRepository;
    private final PostDomainService postDomainService;
    private final TopicDomainService topicDomainService;
    private final FeedApplicationService feedApplicationService;

    public PostDTO getPost(GetPostQuery query) {
        return SocialAssembler.toPostDTO(postDomainService.require(query.getPostId()));
    }

    public PageResult<PostSummaryDTO> listPosts(ListPostsQuery query) {
        int page = page(query.getPage()); int size = size(query.getSize());
        int offset = (page - 1) * size;
        List<Post> posts;
        long total;
        if (query.getAuthorId() != null) {
            posts = postRepository.findByAuthor(query.getAuthorId(), query.getStatus(), offset, size);
            total = postRepository.countByAuthor(query.getAuthorId(), query.getStatus());
        } else {
            posts = postRepository.findPublished(query.getTopicId(), query.getVisibility(), offset, size);
            total = postRepository.countPublished(query.getTopicId(), query.getVisibility());
        }
        return PageResult.of(posts.stream().map(SocialAssembler::toSummary).toList(), total, page, size);
    }

    public PageResult<CommentDTO> listComments(ListCommentsQuery query) {
        int page = page(query.getPage()); int size = size(query.getSize());
        int offset = (page - 1) * size;
        List<Comment> list = commentRepository.findByPost(query.getPostId(), offset, size);
        long total = commentRepository.countByPost(query.getPostId());
        return PageResult.of(list.stream().map(SocialAssembler::toCommentDTO).toList(), total, page, size);
    }

    public CursorPageDTO getFeed(GetFeedQuery query) { return feedApplicationService.query(query); }
    public CursorPageDTO followingFeed(GetFeedQuery query) { query.setFeedType(FeedType.FOLLOWING.name()); return getFeed(query); }
    public CursorPageDTO hotFeed(GetFeedQuery query) { query.setFeedType(FeedType.HOT.name()); query.setOwnerId(0L); return getFeed(query); }
    public CursorPageDTO latestFeed(GetFeedQuery query) { query.setFeedType(FeedType.LATEST.name()); query.setOwnerId(0L); return getFeed(query); }
    public CursorPageDTO myFeed(GetFeedQuery query) { query.setFeedType(FeedType.MY.name()); return getFeed(query); }

    public PageResult<PostSummaryDTO> topicPosts(TopicPostsQuery query) {
        ListPostsQuery q = new ListPostsQuery();
        q.setTopicId(query.getTopicId()); q.setPage(query.getPage()); q.setSize(query.getSize());
        return listPosts(q);
    }

    public PageResult<PostSummaryDTO> listFavorites(ListFavoritesQuery query) {
        int page = page(query.getPage()); int size = size(query.getSize());
        int offset = (page - 1) * size;
        List<Favorite> favs = favoriteRepository.findByUser(query.getUserId(), offset, size);
        long total = favoriteRepository.countByUser(query.getUserId());
        List<PostSummaryDTO> list = favs.stream()
                .map(f -> postRepository.findById(f.getPostId()).map(SocialAssembler::toSummary).orElse(null))
                .filter(x -> x != null).toList();
        return PageResult.of(list, total, page, size);
    }

    public PageResult<FollowUserDTO> listFollowers(ListFollowersQuery query) {
        int page = page(query.getPage()); int size = size(query.getSize());
        int offset = (page - 1) * size;
        List<Follow> list = followRepository.findFollowers(query.getFollowType(), query.getTargetId(), offset, size);
        long total = followRepository.countFollowers(query.getFollowType(), query.getTargetId());
        return PageResult.of(list.stream().map(SocialAssembler::toFollowerDTO).toList(), total, page, size);
    }

    public PageResult<FollowTargetDTO> listFollowing(ListFollowingQuery query) {
        int page = page(query.getPage()); int size = size(query.getSize());
        int offset = (page - 1) * size;
        List<Follow> list = followRepository.findFollowing(query.getFollowerId(), query.getFollowType(), offset, size);
        long total = followRepository.countFollowing(query.getFollowerId(), query.getFollowType());
        return PageResult.of(list.stream().map(SocialAssembler::toFollowingDTO).toList(), total, page, size);
    }

    public boolean isFollowing(IsFollowingQuery query) {
        return followRepository.exists(query.getFollowerId(), query.getFollowType(), query.getTargetId());
    }

    public TopicDTO getTopic(GetTopicQuery query) {
        Topic topic = query.getTopicId() != null ? topicDomainService.require(query.getTopicId())
                : topicRepository.findByCode(query.getTopicCode()).orElseThrow();
        return SocialAssembler.toTopicDTO(topic);
    }

    public List<TopicDTO> listHotTopics(ListHotTopicsQuery query) {
        int limit = query.getLimit() == null ? 20 : query.getLimit();
        return topicRepository.findHot(limit).stream().map(SocialAssembler::toTopicDTO).toList();
    }

    public PageResult<TopicDTO> listTopics(ListTopicsQuery query) {
        int page = page(query.getPage()); int size = size(query.getSize());
        int offset = (page - 1) * size;
        List<Topic> list = topicRepository.findByStatus(query.getStatus(), offset, size);
        long total = topicRepository.countByStatus(query.getStatus());
        return PageResult.of(list.stream().map(SocialAssembler::toTopicDTO).toList(), total, page, size);
    }

    public boolean hasLiked(HasLikedQuery query) {
        return likeRepository.existsActive(query.getUserId(), query.getTargetType(), query.getTargetId());
    }

    private int page(Integer p) { return p == null || p < 1 ? 1 : p; }
    private int size(Integer s) { return s == null ? 20 : Math.min(s, 50); }
}
""")

w("application/service/SocialStatisticsApplicationService.java", """
package com.novaplay.module.social.application.service;

import com.novaplay.module.social.api.dto.*;
import com.novaplay.module.social.domain.model.Post;
import com.novaplay.module.social.domain.model.Topic;
import com.novaplay.module.social.domain.repository.FollowRepository;
import com.novaplay.module.social.domain.repository.PostRepository;
import com.novaplay.module.social.domain.repository.TopicRepository;
import com.novaplay.module.social.domain.service.PostDomainService;
import com.novaplay.module.social.domain.service.TopicDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class SocialStatisticsApplicationService {
    private final PostDomainService postDomainService;
    private final TopicDomainService topicDomainService;
    private final FollowRepository followRepository;
    private final PostRepository postRepository;
    private final TopicRepository topicRepository;

    public PostStatisticsDTO getPostStatistics(GetPostStatisticsQuery query) {
        Post post = postDomainService.require(query.getPostId());
        PostStatisticsDTO dto = new PostStatisticsDTO();
        dto.setPostId(post.getId()); dto.setLikeCount(post.getLikeCount());
        dto.setCommentCount(post.getCommentCount()); dto.setFavoriteCount(post.getFavoriteCount());
        dto.setShareCount(post.getShareCount()); dto.setViewCount(post.getViewCount());
        return dto;
    }

    public UserSocialStatisticsDTO getUserSocialStatistics(GetUserSocialStatisticsQuery query) {
        UserSocialStatisticsDTO dto = new UserSocialStatisticsDTO();
        dto.setUserId(query.getUserId());
        dto.setFollowingCount(followRepository.countFollowing(query.getUserId(), null));
        dto.setFollowersCount(followRepository.countFollowers("USER", query.getUserId()));
        dto.setPostCount(postRepository.countByAuthor(query.getUserId(), "PUBLISHED"));
        return dto;
    }

    public TopicStatisticsDTO getTopicStatistics(GetTopicStatisticsQuery query) {
        Topic topic = topicDomainService.require(query.getTopicId());
        TopicStatisticsDTO dto = new TopicStatisticsDTO();
        dto.setTopicId(topic.getId()); dto.setPostCount(topic.getPostCount()); dto.setHeatScore(topic.getHeatScore());
        return dto;
    }

    public FollowStatisticsDTO getFollowStatistics(GetFollowStatisticsQuery query) {
        FollowStatisticsDTO dto = new FollowStatisticsDTO();
        dto.setFollowType(query.getFollowType()); dto.setTargetId(query.getTargetId());
        dto.setFollowerCount(followRepository.countFollowers(query.getFollowType(), query.getTargetId()));
        dto.setFollowingCount(0L);
        return dto;
    }

    public SocialAdminStatisticsDTO getAdminStatistics() {
        SocialAdminStatisticsDTO dto = new SocialAdminStatisticsDTO();
        dto.setTopicCount(topicRepository.countByStatus(null));
        dto.setPublishedPostCount(postRepository.countPublished(null, null));
        dto.setPostCount(dto.getPublishedPostCount());
        dto.setCommentCount(0L); dto.setLikeCount(0L); dto.setFollowCount(0L);
        return dto;
    }
}
""")

w("application/service/SocialInboundApplicationService.java", """
package com.novaplay.module.social.application.service;

import com.novaplay.module.social.domain.gateway.SocialCacheGateway;
import com.novaplay.module.social.domain.model.Post;
import com.novaplay.module.social.domain.repository.FollowRepository;
import com.novaplay.module.social.domain.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Map;

@Slf4j
@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class SocialInboundApplicationService {
    private final SocialCacheGateway cacheGateway;
    private final PostRepository postRepository;
    private final FollowRepository followRepository;
    private final FeedApplicationService feedApplicationService;

    @Transactional(rollbackFor = Exception.class)
    public void handleInbound(String eventType, String eventId, Map<String, Object> payload) {
        if (eventId != null && !cacheGateway.tryMarkMqProcessed(eventId)) {
            log.debug("Duplicate social inbound event {}", eventId);
            return;
        }
        if (eventType == null) return;
        switch (eventType) {
            case "UserDisabled", "user.disabled" -> hideUserPosts(asLong(payload.get("userId")));
            case "CompanionDisabled", "companion.disabled" -> hideByCompanion(asLong(payload.get("companionId")));
            case "StudioDisabled", "studio.disabled" -> hideByStudio(asLong(payload.get("studioId")));
            case "ReviewApproved", "governance.review.approved" -> log.debug("ReviewApproved noop consumed");
            case "HotKeywordUpdated", "search.hot.updated" -> log.debug("HotKeywordUpdated noop consumed");
            case "PostPublished", "social.post.published" -> feedApplicationService.projectPostPublished(asLong(payload.get("postId")));
            case "PostDeleted", "social.post.deleted" -> feedApplicationService.projectPostDeleted(asLong(payload.get("postId")));
            default -> log.debug("Unhandled social inbound eventType={}", eventType);
        }
    }

    private void hideUserPosts(Long userId) {
        if (userId == null) return;
        postRepository.findByAuthor(userId, "PUBLISHED", 0, 200).forEach(p -> {
            p.hide();
            postRepository.update(p);
            cacheGateway.evictPost(p.getId());
            feedApplicationService.projectPostDeleted(p.getId());
        });
    }

    private void hideByCompanion(Long companionId) {
        if (companionId == null) return;
        // Soft handling: evict follow cache entry for COMPANION
        cacheGateway.evictFollow("COMPANION", companionId);
    }

    private void hideByStudio(Long studioId) {
        if (studioId == null) return;
        cacheGateway.evictFollow("STUDIO", studioId);
    }

    private Long asLong(Object v) {
        if (v == null) return null;
        if (v instanceof Number n) return n.longValue();
        return Long.parseLong(v.toString());
    }
}
""")

print("application services done")
