package com.novaplay.module.social.infrastructure.cache;

import com.novaplay.common.cache.CacheService;
import com.novaplay.module.social.application.support.SocialCacheKeys;
import com.novaplay.module.social.domain.gateway.SocialCacheGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!standalone")
@RequiredArgsConstructor
public class SocialCacheGatewayImpl implements SocialCacheGateway {
    private final CacheService cacheService;

    @Override public void evictPost(Long postId) { if (postId != null) cacheService.delete(SocialCacheKeys.post(postId)); }
    @Override public void evictComment(Long postId) { if (postId != null) cacheService.delete(SocialCacheKeys.comment(postId)); }
    @Override public void evictFeed(String feedType, Long ownerId) {
        if (feedType != null && ownerId != null) cacheService.delete(SocialCacheKeys.feed(feedType, ownerId));
    }
    @Override public void evictFavorite(Long userId) { if (userId != null) cacheService.delete(SocialCacheKeys.favorite(userId)); }
    @Override public void evictFollow(String followType, Long targetId) {
        if (followType != null && targetId != null) cacheService.delete(SocialCacheKeys.follow(followType, targetId));
    }
    @Override public void evictTopic(Long topicId) { if (topicId != null) cacheService.delete(SocialCacheKeys.topic(topicId)); }
    @Override public void evictTopicHot() { cacheService.delete(SocialCacheKeys.topicHot()); }
    @Override public void evictStatistics(String dimension, String id) {
        if (dimension != null && id != null) cacheService.delete(SocialCacheKeys.statistics(dimension, id));
    }
    @Override public boolean tryMarkMqProcessed(String eventId) {
        String key = SocialCacheKeys.mqIdempotent(eventId);
        if (cacheService.exists(key)) return false;
        cacheService.set(key, "1", SocialCacheKeys.MQ_IDEMPOTENT_TTL);
        return true;
    }
}
