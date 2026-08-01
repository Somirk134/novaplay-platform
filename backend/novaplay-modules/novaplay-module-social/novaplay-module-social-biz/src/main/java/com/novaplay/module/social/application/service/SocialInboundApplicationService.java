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
            case "LikeChanged", "social.like.changed" -> feedApplicationService.projectLikeChanged(
                    asString(payload.get("targetType")), asLong(payload.get("targetId")));
            case "CommentCreated", "social.comment.created" -> feedApplicationService.projectCommentChanged(asLong(payload.get("postId")));
            case "CommentDeleted", "social.comment.deleted" -> feedApplicationService.projectCommentChanged(asLong(payload.get("postId")));
            case "FollowChanged", "social.follow.changed" -> feedApplicationService.projectFollowChanged(
                    asLong(payload.get("followerId")), asString(payload.get("followType")),
                    asLong(payload.get("followTargetId")), asBoolean(payload.get("followed")));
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

    private String asString(Object v) {
        return v == null ? null : v.toString();
    }

    private boolean asBoolean(Object v) {
        if (v == null) return false;
        if (v instanceof Boolean b) return b;
        return Boolean.parseBoolean(v.toString());
    }
}
