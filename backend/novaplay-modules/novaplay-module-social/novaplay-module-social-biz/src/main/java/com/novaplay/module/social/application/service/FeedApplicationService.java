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
        String cacheKey = feedType + ":" + ownerId + ":" + query.getCursor() + ":" + query.getSize();
        return cacheGateway.getFeed(cacheKey).orElseGet(() -> {
            int size = query.getSize() == null ? 20 : Math.min(query.getSize(), 50);
            Long cursor = query.getCursor() == null || query.getCursor().isBlank() ? null : Long.parseLong(query.getCursor());
            List<FeedItem> items = feedProjectionRepository.findFeed(feedType, ownerId, cursor, size + 1);
            boolean hasMore = items.size() > size;
            if (hasMore) items = items.subList(0, size);
            CursorPageDTO page = new CursorPageDTO();
            page.setItems(items.stream().map(SocialAssembler::toFeedDTO).toList());
            page.setHasMore(hasMore);
            if (!items.isEmpty()) page.setNextCursor(String.valueOf(items.get(items.size() - 1).getScore()));
            cacheGateway.putFeed(cacheKey, page);
            return page;
        });
    }

    @Transactional(rollbackFor = Exception.class)
    public void projectPostPublished(Long postId) {
        Post post = postRepository.findById(postId).orElse(null);
        if (!PostSpecification.canEnterFeed(post)) return;
        long score = post.getPublishedAt() == null ? System.currentTimeMillis()
                : post.getPublishedAt().atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
        upsert(FeedType.LATEST, 0L, post, score);
        upsert(FeedType.HOT, 0L, post, hotScore(post));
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

    @Transactional(rollbackFor = Exception.class)
    public void projectLikeChanged(String targetType, Long targetId) {
        if (!"POST".equals(targetType)) return;
        Post post = postRepository.findById(targetId).orElse(null);
        if (!PostSpecification.canEnterFeed(post)) return;
        long score = hotScore(post);
        feedProjectionRepository.findByKey(FeedType.HOT.name(), 0L, targetId).ifPresent(item -> {
            upsert(FeedType.HOT, 0L, post, score);
            notifyFeed(FeedType.HOT, 0L);
        });
    }

    @Transactional(rollbackFor = Exception.class)
    public void projectCommentChanged(Long postId) {
        Post post = postRepository.findById(postId).orElse(null);
        if (!PostSpecification.canEnterFeed(post)) return;
        long score = hotScore(post);
        feedProjectionRepository.findByKey(FeedType.HOT.name(), 0L, postId).ifPresent(item -> {
            upsert(FeedType.HOT, 0L, post, score);
            notifyFeed(FeedType.HOT, 0L);
        });
    }

    @Transactional(rollbackFor = Exception.class)
    public void projectFollowChanged(Long followerId, String followType, Long followTargetId, boolean followed) {
        if (!"USER".equals(followType) || followerId == null || followTargetId == null) return;
        if (followed) {
            postRepository.findByAuthor(followTargetId, "PUBLISHED", 0, 200).forEach(post -> {
                if (PostSpecification.canEnterFeed(post)) {
                    long score = post.getPublishedAt() == null ? System.currentTimeMillis()
                            : post.getPublishedAt().atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
                    upsert(FeedType.FOLLOWING, followerId, post, score);
                }
            });
        } else {
            postRepository.findByAuthor(followTargetId, "PUBLISHED", 0, 200).forEach(post ->
                    feedProjectionRepository.deleteByKey(FeedType.FOLLOWING.name(), followerId, post.getId()));
            cacheGateway.evictFeed(FeedType.FOLLOWING.name(), followerId);
        }
        notifyFeed(FeedType.FOLLOWING, followerId);
    }

    private long hotScore(Post post) {
        long base = post.getPublishedAt() == null ? System.currentTimeMillis()
                : post.getPublishedAt().atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
        return base + post.getLikeCount() * 1000L + post.getCommentCount() * 500L;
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
