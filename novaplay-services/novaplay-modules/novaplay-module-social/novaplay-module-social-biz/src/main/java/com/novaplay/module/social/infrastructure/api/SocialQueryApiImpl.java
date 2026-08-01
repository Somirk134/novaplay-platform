package com.novaplay.module.social.infrastructure.api;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.module.social.api.SocialQueryApi;
import com.novaplay.module.social.api.dto.*;
import com.novaplay.module.social.application.service.SocialQueryApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class SocialQueryApiImpl implements SocialQueryApi {
    private final SocialQueryApplicationService queryService;

    @Override public PostDTO getPost(GetPostQuery query) { return queryService.getPost(query); }
    @Override public PageResult<PostSummaryDTO> listPosts(ListPostsQuery query) { return queryService.listPosts(query); }
    @Override public PageResult<CommentDTO> listComments(ListCommentsQuery query) { return queryService.listComments(query); }
    @Override public CursorPageDTO getFeed(GetFeedQuery query) { return queryService.getFeed(query); }
    @Override public CursorPageDTO followingFeed(GetFeedQuery query) { return queryService.followingFeed(query); }
    @Override public CursorPageDTO hotFeed(GetFeedQuery query) { return queryService.hotFeed(query); }
    @Override public CursorPageDTO latestFeed(GetFeedQuery query) { return queryService.latestFeed(query); }
    @Override public CursorPageDTO myFeed(GetFeedQuery query) { return queryService.myFeed(query); }
    @Override public PageResult<PostSummaryDTO> topicPosts(TopicPostsQuery query) { return queryService.topicPosts(query); }
    @Override public PageResult<PostSummaryDTO> listFavorites(ListFavoritesQuery query) { return queryService.listFavorites(query); }
    @Override public PageResult<FollowUserDTO> listFollowers(ListFollowersQuery query) { return queryService.listFollowers(query); }
    @Override public PageResult<FollowTargetDTO> listFollowing(ListFollowingQuery query) { return queryService.listFollowing(query); }
    @Override public boolean isFollowing(IsFollowingQuery query) { return queryService.isFollowing(query); }
    @Override public TopicDTO getTopic(GetTopicQuery query) { return queryService.getTopic(query); }
    @Override public List<TopicDTO> listHotTopics(ListHotTopicsQuery query) { return queryService.listHotTopics(query); }
    @Override public PageResult<TopicDTO> listTopics(ListTopicsQuery query) { return queryService.listTopics(query); }
    @Override public boolean hasLiked(HasLikedQuery query) { return queryService.hasLiked(query); }
}
