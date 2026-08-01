package com.novaplay.module.social.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.social.api.dto.*;
import com.novaplay.module.social.domain.enums.*;
import com.novaplay.module.social.domain.gateway.GovernanceReportGateway;
import com.novaplay.module.social.domain.gateway.SocialCacheGateway;
import com.novaplay.module.social.domain.model.*;
import com.novaplay.module.social.domain.model.vo.ContentBody;
import com.novaplay.module.social.domain.model.vo.FollowTarget;
import com.novaplay.module.social.domain.model.vo.TargetRef;
import com.novaplay.module.social.domain.repository.*;
import com.novaplay.module.social.domain.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplicationServicesCoverageTest {
    @Mock PostRepository postRepository;
    @Mock CommentRepository commentRepository;
    @Mock LikeRepository likeRepository;
    @Mock FavoriteRepository favoriteRepository;
    @Mock FollowRepository followRepository;
    @Mock TopicRepository topicRepository;
    @Mock TopicRelationRepository topicRelationRepository;
    @Mock FeedProjectionRepository feedProjectionRepository;
    @Mock OutboxRepository outboxRepository;
    @Mock SocialCacheGateway cacheGateway;
    @Mock DomainEventPublisher eventPublisher;
    @Mock GovernanceReportGateway governanceReportGateway;

    PostDomainService postDomainService;
    CommentDomainService commentDomainService;
    TopicDomainService topicDomainService;
    OutboxApplicationService outboxService;
    SocialApplicationService socialService;
    TopicApplicationService topicService;
    FeedApplicationService feedService;
    SocialQueryApplicationService queryService;
    SocialStatisticsApplicationService statsService;
    SocialInboundApplicationService inboundService;

    @BeforeEach void setUp() {
        postDomainService = new PostDomainService(postRepository);
        commentDomainService = new CommentDomainService(commentRepository);
        topicDomainService = new TopicDomainService(topicRepository);
        outboxService = new OutboxApplicationService(outboxRepository);
        when(outboxRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        socialService = new SocialApplicationService(postRepository, commentRepository, likeRepository,
                favoriteRepository, followRepository, postDomainService, commentDomainService,
                cacheGateway, outboxService, eventPublisher, governanceReportGateway);
        topicService = new TopicApplicationService(topicRepository, topicDomainService, cacheGateway, outboxService, eventPublisher);
        feedService = new FeedApplicationService(feedProjectionRepository, postRepository, followRepository, cacheGateway, outboxService);
        queryService = new SocialQueryApplicationService(postRepository, commentRepository, likeRepository,
                favoriteRepository, followRepository, topicRepository, topicRelationRepository,
                postDomainService, topicDomainService, feedService, cacheGateway);
        statsService = new SocialStatisticsApplicationService(postDomainService, topicDomainService,
                followRepository, postRepository, topicRepository, commentRepository, likeRepository, cacheGateway);
        inboundService = new SocialInboundApplicationService(cacheGateway, postRepository, followRepository, feedService);
        lenient().when(cacheGateway.getPost(any())).thenReturn(Optional.empty());
        lenient().when(cacheGateway.getComments(any())).thenReturn(Optional.empty());
        lenient().when(cacheGateway.getTopic(any())).thenReturn(Optional.empty());
        lenient().when(cacheGateway.getTopicHot()).thenReturn(Optional.empty());
        lenient().when(cacheGateway.getFeed(any())).thenReturn(Optional.empty());
        lenient().when(cacheGateway.getPostStatistics(any())).thenReturn(Optional.empty());
        lenient().when(cacheGateway.getUserStatistics(any())).thenReturn(Optional.empty());
        lenient().when(cacheGateway.getTopicStatistics(any())).thenReturn(Optional.empty());
    }

    private Post samplePost() {
        Post p = PostFactory.create(1L, "hello", "PUBLIC", null, null, null, null, null, false);
        return Post.builder().id(10L).authorId(1L).content(ContentBody.of("hello")).status(PostStatus.DRAFT)
                .visibility(Visibility.PUBLIC).auditStatus(AuditStatus.PENDING)
                .relation(PostRelation.of(null,null,null)).likeCount(0).commentCount(0).favoriteCount(0)
                .shareCount(0).viewCount(0).draft(true).deleted(false).media(List.of()).tags(List.of()).build();
    }

    @Test void createUpdatePublishHideDeletePost() {
        when(postRepository.save(any())).thenAnswer(inv -> {
            Post p = inv.getArgument(0);
            return Post.builder().id(10L).authorId(p.getAuthorId()).content(p.getContent()).status(p.getStatus())
                    .visibility(p.getVisibility()).auditStatus(p.getAuditStatus()).relation(p.getRelation())
                    .likeCount(0).commentCount(0).favoriteCount(0).shareCount(0).viewCount(0)
                    .draft(p.isDraft()).deleted(false).media(List.of()).tags(List.of()).build();
        });
        CreatePostCommand create = new CreatePostCommand();
        create.setAuthorId(1L); create.setContent("hello"); create.setVisibility("PUBLIC"); create.setSubmitAudit(true);
        assertEquals(10L, socialService.createPost(create));

        Post post = samplePost();
        when(postRepository.findById(10L)).thenReturn(Optional.of(post));
        UpdatePostCommand upd = new UpdatePostCommand();
        upd.setPostId(10L); upd.setOperatorId(1L); upd.setContent("new"); upd.setTopicIds(List.of(1L));
        socialService.updatePost(upd);

        Post pending = Post.builder().id(10L).authorId(1L).content(ContentBody.of("hello"))
                .status(PostStatus.PENDING_AUDIT).visibility(Visibility.PUBLIC).auditStatus(AuditStatus.PENDING)
                .relation(PostRelation.of(null,null,null)).likeCount(0).commentCount(0).favoriteCount(0)
                .shareCount(0).viewCount(0).draft(false).deleted(false).media(List.of()).tags(List.of()).build();
        when(postRepository.findById(10L)).thenReturn(Optional.of(pending));
        PublishPostCommand pub = new PublishPostCommand(); pub.setPostId(10L);
        socialService.publishPost(pub);

        when(postRepository.findById(10L)).thenReturn(Optional.of(Post.builder().id(10L).authorId(1L)
                .content(ContentBody.of("hello")).status(PostStatus.PUBLISHED).visibility(Visibility.PUBLIC)
                .auditStatus(AuditStatus.APPROVED).relation(PostRelation.of(null,null,null))
                .likeCount(0).commentCount(0).favoriteCount(0).shareCount(0).viewCount(0)
                .draft(false).deleted(false).media(List.of()).tags(List.of()).build()));
        HidePostCommand hide = new HidePostCommand(); hide.setPostId(10L); hide.setReason("r");
        socialService.hidePost(hide);

        when(postRepository.findById(10L)).thenReturn(Optional.of(Post.builder().id(10L).authorId(1L)
                .content(ContentBody.of("hello")).status(PostStatus.HIDDEN).visibility(Visibility.PUBLIC)
                .auditStatus(AuditStatus.APPROVED).relation(PostRelation.of(null,null,null))
                .likeCount(0).commentCount(0).favoriteCount(0).shareCount(0).viewCount(0)
                .draft(false).deleted(false).media(List.of()).tags(List.of()).build()));
        DeletePostCommand del = new DeletePostCommand(); del.setPostId(10L); del.setOperatorId(1L);
        socialService.deletePost(del);

        UpdatePostCommand denied = new UpdatePostCommand();
        denied.setPostId(10L); denied.setOperatorId(99L);
        when(postRepository.findById(10L)).thenReturn(Optional.of(samplePost()));
        assertThrows(BusinessException.class, () -> socialService.updatePost(denied));
    }

    @Test void commentLikeFavoriteFollow() {
        Post post = Post.builder().id(10L).authorId(1L).content(ContentBody.of("hello"))
                .status(PostStatus.PUBLISHED).visibility(Visibility.PUBLIC).auditStatus(AuditStatus.APPROVED)
                .relation(PostRelation.of(null,null,null)).likeCount(0).commentCount(0).favoriteCount(0)
                .shareCount(0).viewCount(0).draft(false).deleted(false).media(List.of()).tags(List.of()).build();
        when(postRepository.findById(10L)).thenReturn(Optional.of(post));
        when(commentRepository.save(any())).thenAnswer(inv -> {
            Comment c = inv.getArgument(0);
            return Comment.builder().id(20L).postId(c.getPostId()).userId(c.getUserId()).content(c.getContent())
                    .parentId(c.getParentId()).rootId(c.getRootId()).status(CommentStatus.NORMAL)
                    .likeCount(0).replyCount(0).deleted(false).build();
        });
        CreateCommentCommand cc = new CreateCommentCommand();
        cc.setPostId(10L); cc.setUserId(2L); cc.setContent("nice");
        assertEquals(20L, socialService.createComment(cc));

        Comment parent = Comment.builder().id(20L).postId(10L).userId(2L).content(ContentBody.of("nice"))
                .status(CommentStatus.NORMAL).likeCount(0).replyCount(0).deleted(false).build();
        when(commentRepository.findById(20L)).thenReturn(Optional.of(parent));
        CreateCommentCommand reply = new CreateCommentCommand();
        reply.setPostId(10L); reply.setUserId(3L); reply.setContent("r"); reply.setParentId(20L);
        socialService.createComment(reply);
        socialService.deleteComment(new DeleteCommentCommand() {{ setCommentId(20L); }});

        when(likeRepository.findByUserAndTarget(2L, "POST", 10L)).thenReturn(Optional.empty());
        when(likeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(likeRepository.countByTarget(anyString(), anyLong())).thenReturn(1L);
        LikeCommand like = new LikeCommand(); like.setUserId(2L); like.setTargetType("POST"); like.setTargetId(10L);
        socialService.like(like);

        Like existing = Like.builder().id(1L).userId(2L).target(TargetRef.of("POST", 10L)).active(true).deleted(false).build();
        when(likeRepository.findByUserAndTarget(2L, "POST", 10L)).thenReturn(Optional.of(existing));
        assertThrows(BusinessException.class, () -> socialService.like(like));
        UnlikeCommand unlike = new UnlikeCommand(); unlike.setUserId(2L); unlike.setTargetType("POST"); unlike.setTargetId(10L);
        socialService.unlike(unlike);

        Comment cmt = Comment.builder().id(30L).postId(10L).userId(2L).content(ContentBody.of("c"))
                .status(CommentStatus.NORMAL).likeCount(0).replyCount(0).deleted(false).build();
        when(commentRepository.findById(30L)).thenReturn(Optional.of(cmt));
        when(likeRepository.findByUserAndTarget(2L, "COMMENT", 30L)).thenReturn(Optional.empty());
        LikeCommand likeC = new LikeCommand(); likeC.setUserId(2L); likeC.setTargetType("COMMENT"); likeC.setTargetId(30L);
        socialService.like(likeC);

        when(favoriteRepository.findByUserAndPost(2L, 10L)).thenReturn(Optional.empty());
        when(favoriteRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        FavoritePostCommand fav = new FavoritePostCommand(); fav.setUserId(2L); fav.setPostId(10L);
        socialService.favorite(fav);
        Favorite f = Favorite.builder().id(1L).userId(2L).postId(10L).favoritedAt(LocalDateTime.now()).deleted(false).build();
        when(favoriteRepository.findByUserAndPost(2L, 10L)).thenReturn(Optional.of(f));
        socialService.cancelFavorite(new UnfavoritePostCommand() {{ setUserId(2L); setPostId(10L); }});

        when(followRepository.findPair(2L, "USER", 3L)).thenReturn(Optional.empty());
        when(followRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        FollowCommand fol = new FollowCommand(); fol.setFollowerId(2L); fol.setFollowType("USER"); fol.setFollowTargetId(3L);
        socialService.follow(fol);
        Follow follow = Follow.builder().id(1L).followerId(2L).target(FollowTarget.of("USER", 3L))
                .mutual(false).followedAt(LocalDateTime.now()).deleted(false).build();
        when(followRepository.findPair(2L, "USER", 3L)).thenReturn(Optional.of(follow));
        socialService.unfollow(new UnfollowCommand() {{ setFollowerId(2L); setFollowType("USER"); setFollowTargetId(3L); }});

        when(governanceReportGateway.report(any(), any(), any(), any(), any())).thenReturn(99L);
        assertEquals(99L, socialService.reportPost(new ReportPostCommand() {{
            setPostId(10L); setReporterId(1L); setReportType("SPAM");
        }}));
        when(governanceReportGateway.report(any(), any(), any(), any(), any()))
                .thenThrow(new BusinessException(SocialErrorCode.PERMISSION_DENIED));
        assertThrows(BusinessException.class, () -> socialService.reportPost(new ReportPostCommand() {{
            setPostId(10L); setReporterId(1L); setReportType("SPAM");
        }}));
    }

    @Test void topicFeedQueryStatsInbound() {
        when(topicRepository.existsByCode("T1")).thenReturn(false);
        when(topicRepository.save(any())).thenAnswer(inv -> {
            Topic t = inv.getArgument(0);
            return Topic.builder().id(5L).topicCode(t.getTopicCode()).name(t.getName()).status(TopicStatus.ONLINE)
                    .hotFlag(false).sortOrder(t.getSortOrder()).postCount(0).heatScore(0).deleted(false).build();
        });
        CreateTopicCommand ct = new CreateTopicCommand(); ct.setTopicCode("T1"); ct.setName("n");
        assertEquals(5L, topicService.create(ct));
        Topic topic = Topic.builder().id(5L).topicCode("T1").name("n").status(TopicStatus.ONLINE)
                .hotFlag(false).sortOrder(com.novaplay.module.social.domain.model.vo.SortOrder.of(0))
                .postCount(0).heatScore(0).deleted(false).build();
        when(topicRepository.findById(5L)).thenReturn(Optional.of(topic));
        UpdateTopicCommand ut = new UpdateTopicCommand(); ut.setTopicId(5L); ut.setName("n2");
        topicService.update(ut);
        topicService.offline(new OfflineTopicCommand() {{ setTopicId(5L); }});
        when(topicRepository.findById(5L)).thenReturn(Optional.of(Topic.builder().id(5L).topicCode("T1").name("n")
                .status(TopicStatus.OFFLINE).hotFlag(false).sortOrder(com.novaplay.module.social.domain.model.vo.SortOrder.of(0))
                .postCount(0).heatScore(0).deleted(false).build()));
        topicService.online(new OnlineTopicCommand() {{ setTopicId(5L); }});
        when(topicRepository.findById(5L)).thenReturn(Optional.of(Topic.builder().id(5L).topicCode("T1").name("n")
                .status(TopicStatus.ONLINE).hotFlag(false).sortOrder(com.novaplay.module.social.domain.model.vo.SortOrder.of(0))
                .postCount(0).heatScore(0).deleted(false).build()));
        topicService.disable(new DisableTopicCommand() {{ setTopicId(5L); }});
        when(topicRepository.findById(5L)).thenReturn(Optional.of(Topic.builder().id(5L).topicCode("T1").name("n")
                .status(TopicStatus.OFFLINE).hotFlag(false).sortOrder(com.novaplay.module.social.domain.model.vo.SortOrder.of(0))
                .postCount(0).heatScore(0).deleted(false).build()));
        topicService.enable(new EnableTopicCommand() {{ setTopicId(5L); }});
        when(topicRepository.findById(5L)).thenReturn(Optional.of(Topic.builder().id(5L).topicCode("T1").name("n")
                .status(TopicStatus.OFFLINE).hotFlag(false).sortOrder(com.novaplay.module.social.domain.model.vo.SortOrder.of(0))
                .postCount(0).heatScore(0).deleted(false).build()));
        topicService.markHot(new MarkTopicHotCommand() {{ setTopicId(5L); setHotFlag(true); setSortOrder(1); }});

        when(feedProjectionRepository.findFeed(anyString(), anyLong(), any(), anyInt())).thenReturn(List.of(
                FeedItem.of(FeedType.LATEST, 0L, 1L, 1L, 100L, LocalDateTime.now())));
        GetFeedQuery fq = new GetFeedQuery(); fq.setFeedType("LATEST"); fq.setOwnerId(0L); fq.setSize(20);
        assertFalse(feedService.query(fq).getItems().isEmpty());

        Post published = Post.builder().id(10L).authorId(1L).content(ContentBody.of("hello"))
                .status(PostStatus.PUBLISHED).visibility(Visibility.PUBLIC).auditStatus(AuditStatus.APPROVED)
                .publishedAt(LocalDateTime.now()).relation(PostRelation.of(null,null,null))
                .likeCount(2).commentCount(1).favoriteCount(0).shareCount(0).viewCount(0)
                .draft(false).deleted(false).media(List.of()).tags(List.of()).build();
        when(postRepository.findById(10L)).thenReturn(Optional.of(published));
        when(followRepository.findFollowers(eq("USER"), eq(1L), anyInt(), anyInt())).thenReturn(List.of(
                Follow.builder().followerId(9L).target(FollowTarget.of("USER", 1L)).mutual(false)
                        .followedAt(LocalDateTime.now()).deleted(false).build()));
        when(feedProjectionRepository.upsert(any())).thenAnswer(inv -> inv.getArgument(0));
        feedService.projectPostPublished(10L);
        feedService.projectPostDeleted(10L);
        when(feedProjectionRepository.findByKey(eq("HOT"), eq(0L), eq(10L)))
                .thenReturn(Optional.of(FeedItem.of(FeedType.HOT, 0L, 10L, 1L, 100L, LocalDateTime.now())));
        feedService.projectLikeChanged("POST", 10L);
        feedService.projectCommentChanged(10L);
        when(postRepository.findByAuthor(eq(1L), eq("PUBLISHED"), anyInt(), anyInt())).thenReturn(List.of(published));
        feedService.projectFollowChanged(9L, "USER", 1L, true);
        feedService.projectFollowChanged(9L, "USER", 1L, false);

        when(postRepository.findByAuthor(any(), any(), anyInt(), anyInt())).thenReturn(List.of(published));
        when(postRepository.countByAuthor(any(), any())).thenReturn(1L);
        ListPostsQuery lq = new ListPostsQuery(); lq.setAuthorId(1L); lq.setPage(1); lq.setSize(10);
        assertEquals(1, queryService.listPosts(lq).getTotal());
        when(postRepository.findPublished(any(), any(), anyInt(), anyInt())).thenReturn(List.of(published));
        when(postRepository.countPublished(any(), any())).thenReturn(1L);
        assertEquals(1, queryService.listPosts(new ListPostsQuery()).getTotal());
        when(commentRepository.findByPost(anyLong(), anyInt(), anyInt())).thenReturn(List.of());
        when(commentRepository.countByPost(anyLong())).thenReturn(0L);
        assertEquals(0, queryService.listComments(new ListCommentsQuery() {{ setPostId(10L); }}).getTotal());
        queryService.followingFeed(new GetFeedQuery() {{ setOwnerId(1L); }});
        queryService.hotFeed(new GetFeedQuery());
        queryService.latestFeed(new GetFeedQuery());
        queryService.myFeed(new GetFeedQuery() {{ setOwnerId(1L); }});
        queryService.topicPosts(new TopicPostsQuery() {{ setTopicId(5L); }});
        when(favoriteRepository.findByUser(anyLong(), anyInt(), anyInt())).thenReturn(List.of(
                Favorite.builder().userId(1L).postId(10L).favoritedAt(LocalDateTime.now()).deleted(false).build()));
        when(favoriteRepository.countByUser(anyLong())).thenReturn(1L);
        queryService.listFavorites(new ListFavoritesQuery() {{ setUserId(1L); }});
        when(followRepository.findFollowers(any(), anyLong(), anyInt(), anyInt())).thenReturn(List.of());
        when(followRepository.countFollowers(any(), anyLong())).thenReturn(0L);
        queryService.listFollowers(new ListFollowersQuery() {{ setFollowType("USER"); setTargetId(1L); }});
        when(followRepository.findFollowing(anyLong(), any(), anyInt(), anyInt())).thenReturn(List.of());
        when(followRepository.countFollowing(anyLong(), any())).thenReturn(0L);
        queryService.listFollowing(new ListFollowingQuery() {{ setFollowerId(1L); }});
        when(followRepository.exists(anyLong(), anyString(), anyLong())).thenReturn(true);
        assertTrue(queryService.isFollowing(new IsFollowingQuery() {{ setFollowerId(1L); setFollowType("USER"); setTargetId(2L); }}));
        when(topicRepository.findByCode("T1")).thenReturn(Optional.of(topic));
        queryService.getTopic(new GetTopicQuery() {{ setTopicCode("T1"); }});
        when(topicRepository.findHot(anyInt())).thenReturn(List.of(topic));
        queryService.listHotTopics(new ListHotTopicsQuery() {{ setLimit(5); }});
        when(topicRepository.findByStatus(any(), anyInt(), anyInt())).thenReturn(List.of(topic));
        when(topicRepository.countByStatus(any())).thenReturn(1L);
        queryService.listTopics(new ListTopicsQuery());
        when(likeRepository.existsActive(anyLong(), anyString(), anyLong())).thenReturn(false);
        assertFalse(queryService.hasLiked(new HasLikedQuery() {{ setUserId(1L); setTargetType("POST"); setTargetId(10L); }}));
        assertNotNull(queryService.getPost(new GetPostQuery() {{ setPostId(10L); }}));

        assertNotNull(statsService.getPostStatistics(new GetPostStatisticsQuery() {{ setPostId(10L); }}));
        when(followRepository.countFollowing(anyLong(), isNull())).thenReturn(1L);
        when(followRepository.countFollowers(eq("USER"), anyLong())).thenReturn(2L);
        when(postRepository.countByAuthor(anyLong(), eq("PUBLISHED"))).thenReturn(3L);
        assertEquals(3L, statsService.getUserSocialStatistics(new GetUserSocialStatisticsQuery() {{ setUserId(1L); }}).getPostCount());
        assertNotNull(statsService.getTopicStatistics(new GetTopicStatisticsQuery() {{ setTopicId(5L); }}));
        assertNotNull(statsService.getFollowStatistics(new GetFollowStatisticsQuery() {{ setFollowType("USER"); setTargetId(1L); }}));
        when(topicRepository.countByStatus(isNull())).thenReturn(1L);
        when(postRepository.countPublished(isNull(), isNull())).thenReturn(2L);
        when(commentRepository.countAll()).thenReturn(5L);
        when(likeRepository.countAll()).thenReturn(8L);
        when(followRepository.countAll()).thenReturn(3L);
        assertEquals(2L, statsService.getAdminStatistics().getPublishedPostCount());
        assertEquals(5L, statsService.getAdminStatistics().getCommentCount());

        when(cacheGateway.tryMarkMqProcessed("e1")).thenReturn(true);
        inboundService.handleInbound("user.disabled", "e1", java.util.Map.of("userId", 1L));
        when(cacheGateway.tryMarkMqProcessed("e2")).thenReturn(false);
        inboundService.handleInbound("user.disabled", "e2", java.util.Map.of("userId", 1L));
        when(cacheGateway.tryMarkMqProcessed(anyString())).thenReturn(true);
        inboundService.handleInbound("companion.disabled", "e3", java.util.Map.of("companionId", 1L));
        inboundService.handleInbound("studio.disabled", "e4", java.util.Map.of("studioId", 1L));
        inboundService.handleInbound("governance.review.approved", "e5", java.util.Map.of());
        inboundService.handleInbound("search.hot.updated", "e6", java.util.Map.of());
        inboundService.handleInbound("social.post.published", "e7", java.util.Map.of("postId", 10L));
        inboundService.handleInbound("social.post.deleted", "e8", java.util.Map.of("postId", 10L));
        inboundService.handleInbound("social.like.changed", "e11", java.util.Map.of("targetType", "POST", "targetId", 10L));
        inboundService.handleInbound("social.comment.created", "e12", java.util.Map.of("postId", 10L));
        inboundService.handleInbound("social.follow.changed", "e13", java.util.Map.of("followerId", 9L, "followType", "USER", "followTargetId", 1L, "followed", true));
        inboundService.handleInbound("unknown", "e9", java.util.Map.of());
        inboundService.handleInbound(null, "e10", java.util.Map.of());
    }
}
