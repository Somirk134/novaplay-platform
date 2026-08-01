#!/usr/bin/env python3
"""Generate Social REST, MQ, cache, config, API impls, standalone."""
from pathlib import Path

BIZ = Path(r"E:\code\NovaPlay\novaplay-services\novaplay-modules\novaplay-module-social\novaplay-module-social-biz\src\main\java\com\novaplay\module\social")
RES = Path(r"E:\code\NovaPlay\novaplay-services\novaplay-modules\novaplay-module-social\novaplay-module-social-biz\src\main\resources")

def w(base, rel, content):
    p = base / rel
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(content.strip() + "\n", encoding="utf-8")
    print(rel)

w(BIZ, "infrastructure/cache/SocialCacheGatewayImpl.java", """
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
""")

w(BIZ, "infrastructure/gateway/GovernanceReportGatewayImpl.java", """
package com.novaplay.module.social.infrastructure.gateway;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.social.domain.enums.SocialErrorCode;
import com.novaplay.module.social.domain.gateway.GovernanceReportGateway;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.util.List;

/**
 * Governance Frozen PL currently exposes ReviewReportApi(reviewId only).
 * POST/COMMENT report requires Governance PL extension — non-blocking Design Gap.
 */
@Slf4j
@Component
@Profile("!standalone")
public class GovernanceReportGatewayImpl implements GovernanceReportGateway {
    @Override
    public Long report(String targetType, Long targetId, Long reporterId, String reportType, List<Long> evidenceOssFileIds) {
        log.warn("Governance report for targetType={} targetId={} unavailable via frozen ReviewReportApi", targetType, targetId);
        throw new BusinessException(SocialErrorCode.GOVERNANCE_REPORT_UNAVAILABLE);
    }
}
""")

w(BIZ, "infrastructure/support/SocialMqConstants.java", """
package com.novaplay.module.social.infrastructure.support;

public final class SocialMqConstants {
    private SocialMqConstants() {}
    public static final String SOCIAL_EXCHANGE = "novaplay.social.exchange";
    public static final String INBOUND_QUEUE = "novaplay.social.inbound.queue";
    public static final String FEED_PROJECTION_QUEUE = "novaplay.social.feed.projection.queue";
    public static final String DLQ = "novaplay.social.dlq";
    public static final String DLX = "novaplay.social.dlx";
}
""")

w(BIZ, "infrastructure/mq/OutboxRelay.java", """
package com.novaplay.module.social.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.common.mq.MqPublisher;
import com.novaplay.module.social.domain.model.SocialOutboxEvent;
import com.novaplay.module.social.infrastructure.support.SocialMqConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Slf4j
@Component
@Profile("!standalone")
@RequiredArgsConstructor
public class OutboxRelay {
    private final ObjectProvider<MqPublisher> mqPublisherProvider;

    public boolean relay(SocialOutboxEvent event) {
        MqPublisher publisher = mqPublisherProvider.getIfAvailable();
        if (publisher == null) {
            log.debug("MqPublisher unavailable, skip outbox relay");
            return false;
        }
        try {
            publisher.publish(SocialMqConstants.SOCIAL_EXCHANGE, event.getRoutingKey(),
                    EventEnvelope.of(event.getEventType(), event.getPayloadJson()));
            event.markSent(LocalDateTime.now());
            return true;
        } catch (Exception ex) {
            log.error("Failed to relay outbox event {}", event.getEventId(), ex);
            long delay = event.getRetryCount() >= 2 ? 30 : (event.getRetryCount() == 1 ? 5 : 1);
            event.markFailed(ex.getMessage(), LocalDateTime.now().plusSeconds(delay));
            if (event.getRetryCount() >= 3) {
                event.markFailed("DLQ after 3 retries: " + ex.getMessage(), LocalDateTime.now().plusDays(7));
            }
            return false;
        }
    }
}
""")

w(BIZ, "infrastructure/mq/OutboxScheduler.java", """
package com.novaplay.module.social.infrastructure.mq;

import com.novaplay.module.social.domain.model.SocialOutboxEvent;
import com.novaplay.module.social.domain.repository.OutboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@Profile("!standalone")
@RequiredArgsConstructor
public class OutboxScheduler {
    private final OutboxRepository outboxRepository;
    private final OutboxRelay outboxRelay;

    @Scheduled(fixedDelayString = "${social.outbox.poll-interval-ms:5000}")
    public void poll() {
        List<SocialOutboxEvent> pending = outboxRepository.findPending(LocalDateTime.now(), 50);
        for (SocialOutboxEvent event : pending) {
            if (event.getRetryCount() >= 3) {
                continue;
            }
            outboxRelay.relay(event);
            outboxRepository.update(event);
        }
    }
}
""")

w(BIZ, "infrastructure/mq/SocialInboundConsumer.java", """
package com.novaplay.module.social.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.framework.mq.consumer.AbstractEventConsumer;
import com.novaplay.module.social.application.service.SocialInboundApplicationService;
import com.novaplay.module.social.infrastructure.support.SocialMqConstants;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component("socialInboundConsumer")
@Profile("!standalone")
public class SocialInboundConsumer extends AbstractEventConsumer<SocialInboundConsumer.Payload> {
    public static final String QUEUE = SocialMqConstants.INBOUND_QUEUE;
    private final SocialInboundApplicationService inboundService;

    public SocialInboundConsumer(SocialInboundApplicationService inboundService) {
        super(Payload.class);
        this.inboundService = inboundService;
    }

    @Override
    protected void handleEvent(EventEnvelope<Payload> envelope) {
        if (envelope.getPayload() == null) {
            log.warn("SocialInboundConsumer empty payload eventId={}", envelope.getEventId());
            return;
        }
        Payload p = envelope.getPayload();
        Map<String, Object> map = new HashMap<>();
        map.put("userId", p.getUserId());
        map.put("companionId", p.getCompanionId());
        map.put("studioId", p.getStudioId());
        map.put("postId", p.getPostId());
        map.put("keyword", p.getKeyword());
        map.put("reviewId", p.getReviewId());
        inboundService.handleInbound(envelope.getEventType(), envelope.getEventId(), map);
    }

    @Data
    public static class Payload {
        private Long userId;
        private Long companionId;
        private Long studioId;
        private Long postId;
        private String keyword;
        private Long reviewId;
    }
}
""")

w(BIZ, "infrastructure/mq/FeedProjectionConsumer.java", """
package com.novaplay.module.social.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.framework.mq.consumer.AbstractEventConsumer;
import com.novaplay.module.social.application.service.SocialInboundApplicationService;
import com.novaplay.module.social.infrastructure.support.SocialMqConstants;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component("socialFeedProjectionConsumer")
@Profile("!standalone")
public class FeedProjectionConsumer extends AbstractEventConsumer<FeedProjectionConsumer.Payload> {
    public static final String QUEUE = SocialMqConstants.FEED_PROJECTION_QUEUE;
    private final SocialInboundApplicationService inboundService;

    public FeedProjectionConsumer(SocialInboundApplicationService inboundService) {
        super(Payload.class);
        this.inboundService = inboundService;
    }

    @Override
    protected void handleEvent(EventEnvelope<Payload> envelope) {
        if (envelope.getPayload() == null) return;
        Map<String, Object> map = new HashMap<>();
        map.put("postId", envelope.getPayload().getPostId());
        map.put("authorId", envelope.getPayload().getAuthorId());
        inboundService.handleInbound(envelope.getEventType(), envelope.getEventId(), map);
    }

    @Data
    public static class Payload {
        private Long postId;
        private Long authorId;
    }
}
""")

# API impls
w(BIZ, "infrastructure/api/SocialApiImpl.java", """
package com.novaplay.module.social.infrastructure.api;

import com.novaplay.module.social.api.SocialApi;
import com.novaplay.module.social.api.dto.*;
import com.novaplay.module.social.application.service.SocialApplicationService;
import com.novaplay.module.social.application.service.TopicApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class SocialApiImpl implements SocialApi {
    private final SocialApplicationService socialApplicationService;
    private final TopicApplicationService topicApplicationService;

    @Override public Long createPost(CreatePostCommand command) { return socialApplicationService.createPost(command); }
    @Override public void updatePost(UpdatePostCommand command) { socialApplicationService.updatePost(command); }
    @Override public void publishPost(PublishPostCommand command) { socialApplicationService.publishPost(command); }
    @Override public void deletePost(DeletePostCommand command) { socialApplicationService.deletePost(command); }
    @Override public void hidePost(HidePostCommand command) { socialApplicationService.hidePost(command); }
    @Override public Long createComment(CreateCommentCommand command) { return socialApplicationService.createComment(command); }
    @Override public void deleteComment(DeleteCommentCommand command) { socialApplicationService.deleteComment(command); }
    @Override public void like(LikeCommand command) { socialApplicationService.like(command); }
    @Override public void unlike(UnlikeCommand command) { socialApplicationService.unlike(command); }
    @Override public void favorite(FavoritePostCommand command) { socialApplicationService.favorite(command); }
    @Override public void cancelFavorite(UnfavoritePostCommand command) { socialApplicationService.cancelFavorite(command); }
    @Override public void follow(FollowCommand command) { socialApplicationService.follow(command); }
    @Override public void unfollow(UnfollowCommand command) { socialApplicationService.unfollow(command); }
    @Override public Long createTopic(CreateTopicCommand command) { return topicApplicationService.create(command); }
    @Override public void updateTopic(UpdateTopicCommand command) { topicApplicationService.update(command); }
    @Override public void enableTopic(EnableTopicCommand command) { topicApplicationService.enable(command); }
    @Override public void disableTopic(DisableTopicCommand command) { topicApplicationService.disable(command); }
    @Override public void onlineTopic(OnlineTopicCommand command) { topicApplicationService.online(command); }
    @Override public void offlineTopic(OfflineTopicCommand command) { topicApplicationService.offline(command); }
    @Override public void markTopicHot(MarkTopicHotCommand command) { topicApplicationService.markHot(command); }
    @Override public Long reportPost(ReportPostCommand command) { return socialApplicationService.reportPost(command); }
    @Override public Long reportComment(ReportCommentCommand command) { return socialApplicationService.reportComment(command); }
}
""")

w(BIZ, "infrastructure/api/SocialQueryApiImpl.java", """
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
""")

w(BIZ, "infrastructure/api/SocialStatisticsApiImpl.java", """
package com.novaplay.module.social.infrastructure.api;

import com.novaplay.module.social.api.SocialStatisticsApi;
import com.novaplay.module.social.api.dto.*;
import com.novaplay.module.social.application.service.SocialStatisticsApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class SocialStatisticsApiImpl implements SocialStatisticsApi {
    private final SocialStatisticsApplicationService statisticsService;

    @Override public PostStatisticsDTO getPostStatistics(GetPostStatisticsQuery query) { return statisticsService.getPostStatistics(query); }
    @Override public UserSocialStatisticsDTO getUserSocialStatistics(GetUserSocialStatisticsQuery query) { return statisticsService.getUserSocialStatistics(query); }
    @Override public TopicStatisticsDTO getTopicStatistics(GetTopicStatisticsQuery query) { return statisticsService.getTopicStatistics(query); }
    @Override public FollowStatisticsDTO getFollowStatistics(GetFollowStatisticsQuery query) { return statisticsService.getFollowStatistics(query); }
    @Override public SocialAdminStatisticsDTO getAdminStatistics() { return statisticsService.getAdminStatistics(); }
}
""")

# Controllers
w(BIZ, "interfaces/web/PostController.java", """
package com.novaplay.module.social.interfaces.web;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.common.pojo.Result;
import com.novaplay.module.social.api.SocialApi;
import com.novaplay.module.social.api.SocialQueryApi;
import com.novaplay.module.social.api.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@RestController
@Profile("!standalone")
@RequiredArgsConstructor
@RequestMapping("/api/v1/post")
public class PostController {
    private final SocialApi socialApi;
    private final SocialQueryApi socialQueryApi;

    @GetMapping
    public Result<PageResult<PostSummaryDTO>> list(ListPostsQuery query) {
        return Result.success(socialQueryApi.listPosts(query));
    }

    @PostMapping
    public Result<Long> create(@RequestBody CreatePostCommand command) {
        return Result.success(socialApi.createPost(command));
    }

    @GetMapping("/{id}")
    public Result<PostDTO> detail(@PathVariable Long id, @RequestParam(required = false) Long viewerId) {
        GetPostQuery q = new GetPostQuery(); q.setPostId(id); q.setViewerId(viewerId);
        return Result.success(socialQueryApi.getPost(q));
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody UpdatePostCommand command) {
        command.setPostId(id); socialApi.updatePost(command); return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, @RequestParam Long operatorId,
                               @RequestParam(required = false) String reason) {
        DeletePostCommand cmd = new DeletePostCommand();
        cmd.setPostId(id); cmd.setOperatorId(operatorId); cmd.setReason(reason);
        socialApi.deletePost(cmd); return Result.success();
    }

    @PostMapping("/{id}/like")
    public Result<Void> like(@PathVariable Long id, @RequestParam Long userId) {
        LikeCommand cmd = new LikeCommand(); cmd.setUserId(userId); cmd.setTargetType("POST"); cmd.setTargetId(id);
        socialApi.like(cmd); return Result.success();
    }

    @DeleteMapping("/{id}/like")
    public Result<Void> unlike(@PathVariable Long id, @RequestParam Long userId) {
        UnlikeCommand cmd = new UnlikeCommand(); cmd.setUserId(userId); cmd.setTargetType("POST"); cmd.setTargetId(id);
        socialApi.unlike(cmd); return Result.success();
    }

    @PostMapping("/{id}/report")
    public Result<Long> report(@PathVariable Long id, @RequestBody ReportPostCommand command) {
        command.setPostId(id); return Result.success(socialApi.reportPost(command));
    }
}
""")

w(BIZ, "interfaces/web/CommentController.java", """
package com.novaplay.module.social.interfaces.web;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.common.pojo.Result;
import com.novaplay.module.social.api.SocialApi;
import com.novaplay.module.social.api.SocialQueryApi;
import com.novaplay.module.social.api.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@RestController
@Profile("!standalone")
@RequiredArgsConstructor
@RequestMapping("/api/v1/comment")
public class CommentController {
    private final SocialApi socialApi;
    private final SocialQueryApi socialQueryApi;

    @GetMapping
    public Result<PageResult<CommentDTO>> list(ListCommentsQuery query) {
        return Result.success(socialQueryApi.listComments(query));
    }

    @PostMapping
    public Result<Long> create(@RequestBody CreateCommentCommand command) {
        return Result.success(socialApi.createComment(command));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, @RequestParam Long operatorId) {
        DeleteCommentCommand cmd = new DeleteCommentCommand();
        cmd.setCommentId(id); cmd.setOperatorId(operatorId);
        socialApi.deleteComment(cmd); return Result.success();
    }

    @PostMapping("/{id}/like")
    public Result<Void> like(@PathVariable Long id, @RequestParam Long userId) {
        LikeCommand cmd = new LikeCommand(); cmd.setUserId(userId); cmd.setTargetType("COMMENT"); cmd.setTargetId(id);
        socialApi.like(cmd); return Result.success();
    }
}
""")

w(BIZ, "interfaces/web/FeedController.java", """
package com.novaplay.module.social.interfaces.web;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.social.api.SocialQueryApi;
import com.novaplay.module.social.api.dto.CursorPageDTO;
import com.novaplay.module.social.api.dto.GetFeedQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@RestController
@Profile("!standalone")
@RequiredArgsConstructor
@RequestMapping("/api/v1/feed")
public class FeedController {
    private final SocialQueryApi socialQueryApi;

    @GetMapping
    public Result<CursorPageDTO> feed(GetFeedQuery query) {
        return Result.success(socialQueryApi.getFeed(query));
    }
}
""")

w(BIZ, "interfaces/web/FavoriteController.java", """
package com.novaplay.module.social.interfaces.web;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.common.pojo.Result;
import com.novaplay.module.social.api.SocialApi;
import com.novaplay.module.social.api.SocialQueryApi;
import com.novaplay.module.social.api.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@RestController
@Profile("!standalone")
@RequiredArgsConstructor
@RequestMapping("/api/v1/favorite")
public class FavoriteController {
    private final SocialApi socialApi;
    private final SocialQueryApi socialQueryApi;

    @GetMapping
    public Result<PageResult<PostSummaryDTO>> list(ListFavoritesQuery query) {
        return Result.success(socialQueryApi.listFavorites(query));
    }

    @PostMapping
    public Result<Void> favorite(@RequestBody FavoritePostCommand command) {
        socialApi.favorite(command); return Result.success();
    }

    @DeleteMapping
    public Result<Void> cancel(@RequestParam Long userId, @RequestParam Long postId) {
        UnfavoritePostCommand cmd = new UnfavoritePostCommand();
        cmd.setUserId(userId); cmd.setPostId(postId);
        socialApi.cancelFavorite(cmd); return Result.success();
    }
}
""")

w(BIZ, "interfaces/web/FollowController.java", """
package com.novaplay.module.social.interfaces.web;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.common.pojo.Result;
import com.novaplay.module.social.api.SocialApi;
import com.novaplay.module.social.api.SocialQueryApi;
import com.novaplay.module.social.api.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@RestController
@Profile("!standalone")
@RequiredArgsConstructor
@RequestMapping("/api/v1/follow")
public class FollowController {
    private final SocialApi socialApi;
    private final SocialQueryApi socialQueryApi;

    @GetMapping
    public Result<?> list(@RequestParam(required = false) String mode,
                          ListFollowersQuery followersQuery, ListFollowingQuery followingQuery) {
        if ("following".equalsIgnoreCase(mode)) {
            return Result.success(socialQueryApi.listFollowing(followingQuery));
        }
        return Result.success(socialQueryApi.listFollowers(followersQuery));
    }

    @PostMapping
    public Result<Void> follow(@RequestBody FollowCommand command) {
        socialApi.follow(command); return Result.success();
    }

    @DeleteMapping
    public Result<Void> unfollow(@RequestBody UnfollowCommand command) {
        socialApi.unfollow(command); return Result.success();
    }
}
""")

w(BIZ, "interfaces/web/TopicController.java", """
package com.novaplay.module.social.interfaces.web;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.common.pojo.Result;
import com.novaplay.module.social.api.SocialQueryApi;
import com.novaplay.module.social.api.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@Profile("!standalone")
@RequiredArgsConstructor
@RequestMapping("/api/v1/topic")
public class TopicController {
    private final SocialQueryApi socialQueryApi;

    @GetMapping
    public Result<?> list(@RequestParam(required = false) Boolean hot, ListHotTopicsQuery hotQuery, ListTopicsQuery listQuery) {
        if (Boolean.TRUE.equals(hot)) {
            return Result.success(socialQueryApi.listHotTopics(hotQuery));
        }
        return Result.success(socialQueryApi.listTopics(listQuery));
    }

    @GetMapping("/{idOrCode}")
    public Result<TopicDTO> detail(@PathVariable String idOrCode) {
        GetTopicQuery q = new GetTopicQuery();
        try { q.setTopicId(Long.parseLong(idOrCode)); }
        catch (NumberFormatException ex) { q.setTopicCode(idOrCode); }
        return Result.success(socialQueryApi.getTopic(q));
    }
}
""")

w(BIZ, "interfaces/admin/SocialAdminController.java", """
package com.novaplay.module.social.interfaces.admin;

import com.novaplay.common.pojo.PageResult;
import com.novaplay.common.pojo.Result;
import com.novaplay.module.social.api.SocialApi;
import com.novaplay.module.social.api.SocialQueryApi;
import com.novaplay.module.social.api.SocialStatisticsApi;
import com.novaplay.module.social.api.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;

@RestController
@Profile("!standalone")
@RequiredArgsConstructor
public class SocialAdminController {
    private final SocialApi socialApi;
    private final SocialQueryApi socialQueryApi;
    private final SocialStatisticsApi socialStatisticsApi;

    @GetMapping("/api/v1/admin/post")
    public Result<PageResult<PostSummaryDTO>> posts(ListPostsQuery query) {
        return Result.success(socialQueryApi.listPosts(query));
    }

    @PostMapping("/api/v1/admin/post/{id}/publish")
    public Result<Void> publish(@PathVariable Long id, @RequestParam(required = false) Long operatorId) {
        PublishPostCommand cmd = new PublishPostCommand(); cmd.setPostId(id); cmd.setOperatorId(operatorId);
        socialApi.publishPost(cmd); return Result.success();
    }

    @PostMapping("/api/v1/admin/post/{id}/hide")
    public Result<Void> hide(@PathVariable Long id, @RequestParam(required = false) Long operatorId,
                             @RequestParam(required = false) String reason) {
        HidePostCommand cmd = new HidePostCommand(); cmd.setPostId(id); cmd.setOperatorId(operatorId); cmd.setReason(reason);
        socialApi.hidePost(cmd); return Result.success();
    }

    @DeleteMapping("/api/v1/admin/post/{id}")
    public Result<Void> delete(@PathVariable Long id, @RequestParam(required = false) Long operatorId) {
        DeletePostCommand cmd = new DeletePostCommand(); cmd.setPostId(id); cmd.setOperatorId(operatorId);
        socialApi.deletePost(cmd); return Result.success();
    }

    @GetMapping("/api/v1/admin/topic")
    public Result<PageResult<TopicDTO>> topics(ListTopicsQuery query) {
        return Result.success(socialQueryApi.listTopics(query));
    }

    @PostMapping("/api/v1/admin/topic")
    public Result<Long> createTopic(@RequestBody CreateTopicCommand command) {
        return Result.success(socialApi.createTopic(command));
    }

    @PutMapping("/api/v1/admin/topic/{id}")
    public Result<Void> updateTopic(@PathVariable Long id, @RequestBody UpdateTopicCommand command) {
        command.setTopicId(id); socialApi.updateTopic(command); return Result.success();
    }

    @PostMapping("/api/v1/admin/topic/{id}/online")
    public Result<Void> online(@PathVariable Long id) {
        OnlineTopicCommand cmd = new OnlineTopicCommand(); cmd.setTopicId(id);
        socialApi.onlineTopic(cmd); return Result.success();
    }

    @PostMapping("/api/v1/admin/topic/{id}/offline")
    public Result<Void> offline(@PathVariable Long id) {
        OfflineTopicCommand cmd = new OfflineTopicCommand(); cmd.setTopicId(id);
        socialApi.offlineTopic(cmd); return Result.success();
    }

    @PostMapping("/api/v1/admin/topic/{id}/hot")
    public Result<Void> hot(@PathVariable Long id, @RequestBody MarkTopicHotCommand command) {
        command.setTopicId(id); socialApi.markTopicHot(command); return Result.success();
    }

    @GetMapping("/api/v1/admin/statistics")
    public Result<SocialAdminStatisticsDTO> statistics() {
        return Result.success(socialStatisticsApi.getAdminStatistics());
    }
}
""")

# Config
w(BIZ, "config/SocialModuleConfiguration.java", """
package com.novaplay.module.social.config;

import com.novaplay.common.constant.MqConstants;
import com.novaplay.framework.mq.support.QueueFactory;
import com.novaplay.module.social.domain.repository.*;
import com.novaplay.module.social.domain.service.*;
import com.novaplay.module.social.infrastructure.mq.FeedProjectionConsumer;
import com.novaplay.module.social.infrastructure.mq.SocialInboundConsumer;
import com.novaplay.module.social.infrastructure.support.SocialMqConstants;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@ComponentScan(basePackages = "com.novaplay.module.social")
@EnableScheduling
public class SocialModuleConfiguration {

    @Bean @Profile("!standalone") @ConditionalOnBean(PostRepository.class)
    public PostDomainService postDomainService(PostRepository repository) { return new PostDomainService(repository); }

    @Bean @Profile("!standalone") @ConditionalOnBean(CommentRepository.class)
    public CommentDomainService commentDomainService(CommentRepository repository) { return new CommentDomainService(repository); }

    @Bean @Profile("!standalone") @ConditionalOnBean(LikeRepository.class)
    public LikeDomainService likeDomainService(LikeRepository repository) { return new LikeDomainService(repository); }

    @Bean @Profile("!standalone") @ConditionalOnBean(FavoriteRepository.class)
    public FavoriteDomainService favoriteDomainService(FavoriteRepository repository) { return new FavoriteDomainService(repository); }

    @Bean @Profile("!standalone") @ConditionalOnBean(FollowRepository.class)
    public FollowDomainService followDomainService(FollowRepository repository) { return new FollowDomainService(repository); }

    @Bean @Profile("!standalone") @ConditionalOnBean(TopicRepository.class)
    public TopicDomainService topicDomainService(TopicRepository repository) { return new TopicDomainService(repository); }

    @Configuration
    @Profile("!standalone")
    @ConditionalOnClass(SimpleMessageListenerContainer.class)
    @ConditionalOnBean(ConnectionFactory.class)
    @ConditionalOnProperty(prefix = "spring.rabbitmq", name = "host")
    static class SocialMqConfiguration {
        private Binding bind(Queue queue, String routingKey) {
            TopicExchange exchange = new TopicExchange(MqConstants.DOMAIN_EVENTS_EXCHANGE, true, false);
            return BindingBuilder.bind(queue).to(exchange).with(routingKey);
        }

        @Bean public Queue socialInboundQueue() { return QueueFactory.durableWithDlx(SocialInboundConsumer.QUEUE); }
        @Bean public Queue socialFeedProjectionQueue() { return QueueFactory.durableWithDlx(FeedProjectionConsumer.QUEUE); }
        @Bean public TopicExchange socialExchange() { return new TopicExchange(SocialMqConstants.SOCIAL_EXCHANGE, true, false); }

        @Bean public Binding socialUserDisabledBinding(Queue socialInboundQueue) { return bind(socialInboundQueue, "user.disabled"); }
        @Bean public Binding socialCompanionDisabledBinding(Queue socialInboundQueue) { return bind(socialInboundQueue, "companion.disabled"); }
        @Bean public Binding socialStudioDisabledBinding(Queue socialInboundQueue) { return bind(socialInboundQueue, "studio.disabled"); }
        @Bean public Binding socialReviewApprovedBinding(Queue socialInboundQueue) { return bind(socialInboundQueue, "governance.review.approved"); }
        @Bean public Binding socialHotUpdatedBinding(Queue socialInboundQueue) { return bind(socialInboundQueue, "search.hot.updated"); }

        @Bean public Binding feedPostPublishedBinding(Queue socialFeedProjectionQueue) {
            return BindingBuilder.bind(socialFeedProjectionQueue)
                    .to(new TopicExchange(SocialMqConstants.SOCIAL_EXCHANGE, true, false))
                    .with("social.post.published");
        }
        @Bean public Binding feedPostDeletedBinding(Queue socialFeedProjectionQueue) {
            return BindingBuilder.bind(socialFeedProjectionQueue)
                    .to(new TopicExchange(SocialMqConstants.SOCIAL_EXCHANGE, true, false))
                    .with("social.post.deleted");
        }
    }
}
""")

# Standalone no-op repos
w(BIZ, "config/StandaloneSocialPersistenceConfiguration.java", """
package com.novaplay.module.social.config;

import com.novaplay.module.social.domain.model.*;
import com.novaplay.module.social.domain.repository.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Configuration
@Profile("standalone")
public class StandaloneSocialPersistenceConfiguration {

    @Bean public PostRepository postRepository() {
        return new PostRepository() {
            @Override public Optional<Post> findById(Long id) { return Optional.empty(); }
            @Override public List<Post> findByAuthor(Long authorId, String status, int offset, int limit) { return List.of(); }
            @Override public long countByAuthor(Long authorId, String status) { return 0L; }
            @Override public List<Post> findPublished(Long topicId, String visibility, int offset, int limit) { return List.of(); }
            @Override public long countPublished(Long topicId, String visibility) { return 0L; }
            @Override public Post save(Post post) { return post; }
            @Override public void update(Post post) { }
        };
    }

    @Bean public CommentRepository commentRepository() {
        return new CommentRepository() {
            @Override public Optional<Comment> findById(Long id) { return Optional.empty(); }
            @Override public List<Comment> findByPost(Long postId, int offset, int limit) { return List.of(); }
            @Override public long countByPost(Long postId) { return 0L; }
            @Override public Comment save(Comment comment) { return comment; }
            @Override public void update(Comment comment) { }
        };
    }

    @Bean public LikeRepository likeRepository() {
        return new LikeRepository() {
            @Override public Optional<Like> findById(Long id) { return Optional.empty(); }
            @Override public Optional<Like> findByUserAndTarget(Long userId, String targetType, Long targetId) { return Optional.empty(); }
            @Override public boolean existsActive(Long userId, String targetType, Long targetId) { return false; }
            @Override public Like save(Like like) { return like; }
            @Override public void update(Like like) { }
            @Override public long countByTarget(String targetType, Long targetId) { return 0L; }
        };
    }

    @Bean public FavoriteRepository favoriteRepository() {
        return new FavoriteRepository() {
            @Override public Optional<Favorite> findById(Long id) { return Optional.empty(); }
            @Override public Optional<Favorite> findByUserAndPost(Long userId, Long postId) { return Optional.empty(); }
            @Override public boolean exists(Long userId, Long postId) { return false; }
            @Override public List<Favorite> findByUser(Long userId, int offset, int limit) { return List.of(); }
            @Override public long countByUser(Long userId) { return 0L; }
            @Override public Favorite save(Favorite favorite) { return favorite; }
            @Override public void update(Favorite favorite) { }
        };
    }

    @Bean public FollowRepository followRepository() {
        return new FollowRepository() {
            @Override public Optional<Follow> findById(Long id) { return Optional.empty(); }
            @Override public Optional<Follow> findPair(Long followerId, String followType, Long targetId) { return Optional.empty(); }
            @Override public boolean exists(Long followerId, String followType, Long targetId) { return false; }
            @Override public List<Follow> findFollowers(String followType, Long targetId, int offset, int limit) { return List.of(); }
            @Override public long countFollowers(String followType, Long targetId) { return 0L; }
            @Override public List<Follow> findFollowing(Long followerId, String followType, int offset, int limit) { return List.of(); }
            @Override public long countFollowing(Long followerId, String followType) { return 0L; }
            @Override public Follow save(Follow follow) { return follow; }
            @Override public void update(Follow follow) { }
        };
    }

    @Bean public TopicRepository topicRepository() {
        return new TopicRepository() {
            @Override public Optional<Topic> findById(Long id) { return Optional.empty(); }
            @Override public Optional<Topic> findByCode(String topicCode) { return Optional.empty(); }
            @Override public boolean existsByCode(String topicCode) { return false; }
            @Override public List<Topic> findHot(int limit) { return List.of(); }
            @Override public List<Topic> findByStatus(String status, int offset, int limit) { return List.of(); }
            @Override public long countByStatus(String status) { return 0L; }
            @Override public Topic save(Topic topic) { return topic; }
            @Override public void update(Topic topic) { }
        };
    }

    @Bean public FeedProjectionRepository feedProjectionRepository() {
        return new FeedProjectionRepository() {
            @Override public Optional<FeedItem> findByKey(String feedType, Long ownerId, Long postId) { return Optional.empty(); }
            @Override public List<FeedItem> findFeed(String feedType, Long ownerId, Long cursorScore, int limit) { return List.of(); }
            @Override public FeedItem upsert(FeedItem item) { return item; }
            @Override public void deleteByKey(String feedType, Long ownerId, Long postId) { }
            @Override public void deleteByPost(Long postId) { }
        };
    }

    @Bean public OutboxRepository outboxRepository() {
        return new OutboxRepository() {
            @Override public SocialOutboxEvent save(SocialOutboxEvent event) { return event; }
            @Override public void update(SocialOutboxEvent event) { }
            @Override public List<SocialOutboxEvent> findPending(LocalDateTime before, int limit) { return List.of(); }
        };
    }

    @Bean public TopicRelationRepository topicRelationRepository() {
        return new TopicRelationRepository() {
            @Override public void replaceRelations(Long postId, List<Long> topicIds) { }
            @Override public List<Long> findTopicIdsByPost(Long postId) { return List.of(); }
            @Override public List<Long> findPostIdsByTopic(Long topicId, int offset, int limit) { return List.of(); }
            @Override public long countPostsByTopic(Long topicId) { return 0L; }
        };
    }
}
""")

w(RES, "META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports", """
com.novaplay.module.social.config.SocialModuleConfiguration
com.novaplay.module.social.config.StandaloneSocialPersistenceConfiguration
""")

print("REST/MQ/config done")
