package com.novaplay.module.social.api;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.module.social.api.dto.*;
import java.util.List;

public interface SocialQueryApi {
    PostDTO getPost(GetPostQuery query);
    PageResult<PostSummaryDTO> listPosts(ListPostsQuery query);
    PageResult<CommentDTO> listComments(ListCommentsQuery query);
    CursorPageDTO getFeed(GetFeedQuery query);
    CursorPageDTO followingFeed(GetFeedQuery query);
    CursorPageDTO hotFeed(GetFeedQuery query);
    CursorPageDTO latestFeed(GetFeedQuery query);
    CursorPageDTO myFeed(GetFeedQuery query);
    PageResult<PostSummaryDTO> topicPosts(TopicPostsQuery query);
    PageResult<PostSummaryDTO> listFavorites(ListFavoritesQuery query);
    PageResult<FollowUserDTO> listFollowers(ListFollowersQuery query);
    PageResult<FollowTargetDTO> listFollowing(ListFollowingQuery query);
    boolean isFollowing(IsFollowingQuery query);
    TopicDTO getTopic(GetTopicQuery query);
    List<TopicDTO> listHotTopics(ListHotTopicsQuery query);
    PageResult<TopicDTO> listTopics(ListTopicsQuery query);
    boolean hasLiked(HasLikedQuery query);
}
