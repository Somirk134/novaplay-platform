package com.novaplay.module.social.domain.gateway;

import com.novaplay.module.social.api.dto.*;
import java.util.List;
import java.util.Optional;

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

    Optional<PostDTO> getPost(Long postId);
    void putPost(Long postId, PostDTO dto);

    Optional<List<CommentDTO>> getComments(Long postId);
    void putComments(Long postId, List<CommentDTO> comments);

    Optional<CursorPageDTO> getFeed(String cacheKey);
    void putFeed(String cacheKey, CursorPageDTO page);

    Optional<TopicDTO> getTopic(Long topicId);
    void putTopic(Long topicId, TopicDTO dto);

    Optional<List<TopicDTO>> getTopicHot();
    void putTopicHot(List<TopicDTO> topics);

    Optional<PostStatisticsDTO> getPostStatistics(Long postId);
    void putPostStatistics(Long postId, PostStatisticsDTO dto);

    Optional<UserSocialStatisticsDTO> getUserStatistics(Long userId);
    void putUserStatistics(Long userId, UserSocialStatisticsDTO dto);

    Optional<TopicStatisticsDTO> getTopicStatistics(Long topicId);
    void putTopicStatistics(Long topicId, TopicStatisticsDTO dto);
}
