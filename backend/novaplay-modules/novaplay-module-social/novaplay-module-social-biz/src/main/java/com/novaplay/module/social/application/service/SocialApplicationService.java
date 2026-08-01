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
        LikeCommand likeCmd = new LikeCommand();
        likeCmd.setUserId(cmd.getUserId());
        likeCmd.setTargetType(cmd.getTargetType());
        likeCmd.setTargetId(cmd.getTargetId());
        publishLike(likeCmd, false);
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
