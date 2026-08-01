package com.novaplay.module.social.application.service;

import com.novaplay.module.social.api.dto.*;
import com.novaplay.module.social.domain.gateway.SocialCacheGateway;
import com.novaplay.module.social.domain.model.Post;
import com.novaplay.module.social.domain.model.Topic;
import com.novaplay.module.social.domain.repository.*;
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
    private final CommentRepository commentRepository;
    private final LikeRepository likeRepository;
    private final SocialCacheGateway cacheGateway;

    public PostStatisticsDTO getPostStatistics(GetPostStatisticsQuery query) {
        return cacheGateway.getPostStatistics(query.getPostId()).orElseGet(() -> {
            Post post = postDomainService.require(query.getPostId());
            PostStatisticsDTO dto = new PostStatisticsDTO();
            dto.setPostId(post.getId()); dto.setLikeCount(post.getLikeCount());
            dto.setCommentCount(post.getCommentCount()); dto.setFavoriteCount(post.getFavoriteCount());
            dto.setShareCount(post.getShareCount()); dto.setViewCount(post.getViewCount());
            cacheGateway.putPostStatistics(query.getPostId(), dto);
            return dto;
        });
    }

    public UserSocialStatisticsDTO getUserSocialStatistics(GetUserSocialStatisticsQuery query) {
        return cacheGateway.getUserStatistics(query.getUserId()).orElseGet(() -> {
            UserSocialStatisticsDTO dto = new UserSocialStatisticsDTO();
            dto.setUserId(query.getUserId());
            dto.setFollowingCount(followRepository.countFollowing(query.getUserId(), null));
            dto.setFollowersCount(followRepository.countFollowers("USER", query.getUserId()));
            dto.setPostCount(postRepository.countByAuthor(query.getUserId(), "PUBLISHED"));
            cacheGateway.putUserStatistics(query.getUserId(), dto);
            return dto;
        });
    }

    public TopicStatisticsDTO getTopicStatistics(GetTopicStatisticsQuery query) {
        return cacheGateway.getTopicStatistics(query.getTopicId()).orElseGet(() -> {
            Topic topic = topicDomainService.require(query.getTopicId());
            TopicStatisticsDTO dto = new TopicStatisticsDTO();
            dto.setTopicId(topic.getId()); dto.setPostCount(topic.getPostCount()); dto.setHeatScore(topic.getHeatScore());
            cacheGateway.putTopicStatistics(query.getTopicId(), dto);
            return dto;
        });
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
        dto.setCommentCount(commentRepository.countAll());
        dto.setLikeCount(likeRepository.countAll());
        dto.setFollowCount(followRepository.countAll());
        return dto;
    }
}
