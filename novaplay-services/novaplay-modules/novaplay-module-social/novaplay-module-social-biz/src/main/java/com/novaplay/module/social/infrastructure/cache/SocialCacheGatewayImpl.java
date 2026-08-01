package com.novaplay.module.social.infrastructure.cache;

import com.novaplay.common.cache.CacheService;
import com.novaplay.module.social.application.support.SocialCacheKeys;
import com.novaplay.module.social.api.dto.*;
import com.novaplay.module.social.domain.gateway.SocialCacheGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;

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

    @Override public Optional<PostDTO> getPost(Long postId) {
        return postId == null ? Optional.empty() : cacheService.get(SocialCacheKeys.post(postId), PostDTO.class);
    }
    @Override public void putPost(Long postId, PostDTO dto) {
        if (postId != null && dto != null) cacheService.set(SocialCacheKeys.post(postId), dto, SocialCacheKeys.POST_TTL);
    }

    @Override public Optional<List<CommentDTO>> getComments(Long postId) {
        return postId == null ? Optional.empty() : cacheService.get(SocialCacheKeys.comment(postId), List.class)
                .map(list -> (List<CommentDTO>) list);
    }
    @Override public void putComments(Long postId, List<CommentDTO> comments) {
        if (postId != null && comments != null) cacheService.set(SocialCacheKeys.comment(postId), comments, SocialCacheKeys.COMMENT_TTL);
    }

    @Override public Optional<CursorPageDTO> getFeed(String cacheKey) {
        return cacheKey == null ? Optional.empty() : cacheService.get(SocialCacheKeys.feed("page", 0L) + ":" + cacheKey, CursorPageDTO.class);
    }
    @Override public void putFeed(String cacheKey, CursorPageDTO page) {
        if (cacheKey != null && page != null) cacheService.set(SocialCacheKeys.feed("page", 0L) + ":" + cacheKey, page, SocialCacheKeys.FEED_TTL);
    }

    @Override public Optional<TopicDTO> getTopic(Long topicId) {
        return topicId == null ? Optional.empty() : cacheService.get(SocialCacheKeys.topic(topicId), TopicDTO.class);
    }
    @Override public void putTopic(Long topicId, TopicDTO dto) {
        if (topicId != null && dto != null) cacheService.set(SocialCacheKeys.topic(topicId), dto, SocialCacheKeys.TOPIC_TTL);
    }

    @Override public Optional<List<TopicDTO>> getTopicHot() {
        return cacheService.get(SocialCacheKeys.topicHot(), List.class).map(list -> (List<TopicDTO>) list);
    }
    @Override public void putTopicHot(List<TopicDTO> topics) {
        if (topics != null) cacheService.set(SocialCacheKeys.topicHot(), topics, SocialCacheKeys.TOPIC_TTL);
    }

    @Override public Optional<PostStatisticsDTO> getPostStatistics(Long postId) {
        return postId == null ? Optional.empty() : cacheService.get(SocialCacheKeys.statistics("post", String.valueOf(postId)), PostStatisticsDTO.class);
    }
    @Override public void putPostStatistics(Long postId, PostStatisticsDTO dto) {
        if (postId != null && dto != null) cacheService.set(SocialCacheKeys.statistics("post", String.valueOf(postId)), dto, SocialCacheKeys.STATISTICS_TTL);
    }

    @Override public Optional<UserSocialStatisticsDTO> getUserStatistics(Long userId) {
        return userId == null ? Optional.empty() : cacheService.get(SocialCacheKeys.statistics("user", String.valueOf(userId)), UserSocialStatisticsDTO.class);
    }
    @Override public void putUserStatistics(Long userId, UserSocialStatisticsDTO dto) {
        if (userId != null && dto != null) cacheService.set(SocialCacheKeys.statistics("user", String.valueOf(userId)), dto, SocialCacheKeys.STATISTICS_TTL);
    }

    @Override public Optional<TopicStatisticsDTO> getTopicStatistics(Long topicId) {
        return topicId == null ? Optional.empty() : cacheService.get(SocialCacheKeys.statistics("topic", String.valueOf(topicId)), TopicStatisticsDTO.class);
    }
    @Override public void putTopicStatistics(Long topicId, TopicStatisticsDTO dto) {
        if (topicId != null && dto != null) cacheService.set(SocialCacheKeys.statistics("topic", String.valueOf(topicId)), dto, SocialCacheKeys.STATISTICS_TTL);
    }
}
