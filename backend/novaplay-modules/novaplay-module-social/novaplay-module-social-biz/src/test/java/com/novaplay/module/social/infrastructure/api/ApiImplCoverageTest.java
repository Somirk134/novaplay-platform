package com.novaplay.module.social.infrastructure.api;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.module.social.api.dto.*;
import com.novaplay.module.social.application.service.SocialApplicationService;
import com.novaplay.module.social.application.service.SocialQueryApplicationService;
import com.novaplay.module.social.application.service.SocialStatisticsApplicationService;
import com.novaplay.module.social.application.service.TopicApplicationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApiImplCoverageTest {

    @Mock private SocialApplicationService socialApplicationService;
    @Mock private TopicApplicationService topicApplicationService;
    @Mock private SocialQueryApplicationService queryApplicationService;
    @Mock private SocialStatisticsApplicationService statisticsApplicationService;
    @InjectMocks private SocialApiImpl socialApi;
    private SocialQueryApiImpl socialQueryApi;
    private SocialStatisticsApiImpl socialStatisticsApi;

    @org.junit.jupiter.api.BeforeEach void init() {
        socialQueryApi = new SocialQueryApiImpl(queryApplicationService);
        socialStatisticsApi = new SocialStatisticsApiImpl(statisticsApplicationService);
    }

    @Test void socialApiDelegates() {
        when(socialApplicationService.createPost(any())).thenReturn(1L);
        when(topicApplicationService.create(any())).thenReturn(2L);
        when(socialApplicationService.reportPost(any())).thenReturn(3L);
        assertEquals(1L, socialApi.createPost(new CreatePostCommand()));
        socialApi.updatePost(new UpdatePostCommand());
        socialApi.publishPost(new PublishPostCommand());
        socialApi.deletePost(new DeletePostCommand());
        socialApi.hidePost(new HidePostCommand());
        when(socialApplicationService.createComment(any())).thenReturn(4L);
        assertEquals(4L, socialApi.createComment(new CreateCommentCommand()));
        socialApi.deleteComment(new DeleteCommentCommand());
        socialApi.like(new LikeCommand());
        socialApi.unlike(new UnlikeCommand());
        socialApi.favorite(new FavoritePostCommand());
        socialApi.cancelFavorite(new UnfavoritePostCommand());
        socialApi.follow(new FollowCommand());
        socialApi.unfollow(new UnfollowCommand());
        assertEquals(2L, socialApi.createTopic(new CreateTopicCommand()));
        socialApi.updateTopic(new UpdateTopicCommand());
        socialApi.enableTopic(new EnableTopicCommand());
        socialApi.disableTopic(new DisableTopicCommand());
        socialApi.onlineTopic(new OnlineTopicCommand());
        socialApi.offlineTopic(new OfflineTopicCommand());
        socialApi.markTopicHot(new MarkTopicHotCommand());
        assertEquals(3L, socialApi.reportPost(new ReportPostCommand()));
        when(socialApplicationService.reportComment(any())).thenReturn(5L);
        assertEquals(5L, socialApi.reportComment(new ReportCommentCommand()));
    }

    @Test void queryApiDelegates() {
        when(queryApplicationService.getPost(any())).thenReturn(new PostDTO());
        when(queryApplicationService.listPosts(any())).thenReturn(PageResult.of(List.of(), 0, 1, 20));
        when(queryApplicationService.listComments(any())).thenReturn(PageResult.of(List.of(), 0, 1, 20));
        CursorPageDTO feedPage = new CursorPageDTO();
        when(queryApplicationService.getFeed(any())).thenReturn(feedPage);
        when(queryApplicationService.followingFeed(any())).thenReturn(feedPage);
        when(queryApplicationService.hotFeed(any())).thenReturn(feedPage);
        when(queryApplicationService.latestFeed(any())).thenReturn(feedPage);
        when(queryApplicationService.myFeed(any())).thenReturn(feedPage);
        when(queryApplicationService.topicPosts(any())).thenReturn(PageResult.of(List.of(), 0, 1, 20));
        when(queryApplicationService.listFavorites(any())).thenReturn(PageResult.of(List.of(), 0, 1, 20));
        when(queryApplicationService.listFollowers(any())).thenReturn(PageResult.of(List.of(), 0, 1, 20));
        when(queryApplicationService.listFollowing(any())).thenReturn(PageResult.of(List.of(), 0, 1, 20));
        when(queryApplicationService.isFollowing(any())).thenReturn(true);
        when(queryApplicationService.getTopic(any())).thenReturn(new TopicDTO());
        when(queryApplicationService.listHotTopics(any())).thenReturn(List.of());
        when(queryApplicationService.listTopics(any())).thenReturn(PageResult.of(List.of(), 0, 1, 20));
        when(queryApplicationService.hasLiked(any())).thenReturn(false);

        assertNotNull(socialQueryApi.getPost(new GetPostQuery()));
        assertNotNull(socialQueryApi.listPosts(new ListPostsQuery()));
        assertNotNull(socialQueryApi.listComments(new ListCommentsQuery()));
        assertNotNull(socialQueryApi.getFeed(new GetFeedQuery()));
        assertNotNull(socialQueryApi.followingFeed(new GetFeedQuery()));
        assertNotNull(socialQueryApi.hotFeed(new GetFeedQuery()));
        assertNotNull(socialQueryApi.latestFeed(new GetFeedQuery()));
        assertNotNull(socialQueryApi.myFeed(new GetFeedQuery()));
        assertNotNull(socialQueryApi.topicPosts(new TopicPostsQuery()));
        assertNotNull(socialQueryApi.listFavorites(new ListFavoritesQuery()));
        assertNotNull(socialQueryApi.listFollowers(new ListFollowersQuery()));
        assertNotNull(socialQueryApi.listFollowing(new ListFollowingQuery()));
        assertTrue(socialQueryApi.isFollowing(new IsFollowingQuery()));
        assertNotNull(socialQueryApi.getTopic(new GetTopicQuery()));
        assertNotNull(socialQueryApi.listHotTopics(new ListHotTopicsQuery()));
        assertNotNull(socialQueryApi.listTopics(new ListTopicsQuery()));
        assertFalse(socialQueryApi.hasLiked(new HasLikedQuery()));
    }

    @Test void statisticsApiDelegates() {
        when(statisticsApplicationService.getPostStatistics(any())).thenReturn(new PostStatisticsDTO());
        when(statisticsApplicationService.getUserSocialStatistics(any())).thenReturn(new UserSocialStatisticsDTO());
        when(statisticsApplicationService.getTopicStatistics(any())).thenReturn(new TopicStatisticsDTO());
        when(statisticsApplicationService.getFollowStatistics(any())).thenReturn(new FollowStatisticsDTO());
        when(statisticsApplicationService.getAdminStatistics()).thenReturn(new SocialAdminStatisticsDTO());
        assertNotNull(socialStatisticsApi.getPostStatistics(new GetPostStatisticsQuery()));
        assertNotNull(socialStatisticsApi.getUserSocialStatistics(new GetUserSocialStatisticsQuery()));
        assertNotNull(socialStatisticsApi.getTopicStatistics(new GetTopicStatisticsQuery()));
        assertNotNull(socialStatisticsApi.getFollowStatistics(new GetFollowStatisticsQuery()));
        assertNotNull(socialStatisticsApi.getAdminStatistics());
    }
}
