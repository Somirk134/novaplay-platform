package com.novaplay.module.social.domain.gateway;

public interface SocialCacheGateway {
    void evictPost(Long postId);
    void evictComment(Long postId);
    void evictFeed(String feedType, Long ownerId);
    void evictFavorite(Long userId);
    void evictFollow(String followType, Long targetId);
    void evictTopic(Long topicId);
    void evictTopicHot();
    void evictStatistics(String dimension, String id);
    boolean tryMarkMqProcessed(String eventId);
}
