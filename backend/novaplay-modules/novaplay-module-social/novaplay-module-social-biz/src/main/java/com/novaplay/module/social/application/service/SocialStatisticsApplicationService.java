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
