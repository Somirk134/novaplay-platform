#!/usr/bin/env python3
"""Generate Social Domain infrastructure + config + controllers + application."""
from pathlib import Path

BIZ = Path(r"E:\code\NovaPlay\novaplay-services\novaplay-modules\novaplay-module-social\novaplay-module-social-biz\src\main\java\com\novaplay\module\social")

def w(rel, content):
    p = BIZ / rel
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(content.strip() + "\n", encoding="utf-8")
    print(rel)

# DataObjects
dos = {
    "SocialPostDO": ("social_post", """
    private Long authorId;
    private String content;
    private String status;
    private String visibility;
    private String auditStatus;
    private Long auditTaskId;
    private java.time.LocalDateTime publishedAt;
    private Long gameId;
    private Long companionId;
    private Long studioId;
    private String coverUrl;
    private Long likeCount;
    private Long commentCount;
    private Long favoriteCount;
    private Long shareCount;
    private Long viewCount;
    private Integer isDraft;
    private String ipRegion;
    private String extJson;
"""),
    "SocialPostMediaDO": ("social_post_media", """
    private Long postId;
    private String mediaType;
    private Long ossFileId;
    private String mediaUrl;
    private String coverUrl;
    private Integer width;
    private Integer height;
    private Integer durationMs;
    private Integer sortOrder;
    private String auditStatus;
"""),
    "SocialPostCommentDO": ("social_post_comment", """
    private Long postId;
    private Long userId;
    private String content;
    private Long parentId;
    private Long rootId;
    private Long replyToUserId;
    private String status;
    private Long likeCount;
    private Long replyCount;
    private String ipRegion;
"""),
    "SocialPostLikeDO": ("social_post_like", """
    private Long userId;
    private String targetType;
    private Long targetId;
    private Integer status;
"""),
    "SocialFavoriteDO": ("social_favorite", """
    private Long userId;
    private Long postId;
    private java.time.LocalDateTime favoritedAt;
"""),
    "SocialFollowDO": ("social_follow", """
    private Long followerId;
    private String followType;
    private Long followTargetId;
    private Integer isMutual;
    private java.time.LocalDateTime followedAt;
"""),
    "SocialTopicDO": ("social_topic", """
    private String topicCode;
    private String name;
    private String description;
    private String coverUrl;
    private String status;
    private Integer hotFlag;
    private Integer sortOrder;
    private Long postCount;
    private Long heatScore;
"""),
    "SocialTopicRelationDO": ("social_topic_relation", """
    private Long postId;
    private Long topicId;
"""),
    "SocialFeedProjectionDO": ("social_feed_projection", """
    private String feedType;
    private Long ownerId;
    private Long postId;
    private Long authorId;
    private Long score;
    private java.time.LocalDateTime publishedAt;
    private String extJson;
"""),
    "SocialOutboxEventDO": ("social_outbox_event", """
    private String eventId;
    private String eventType;
    private String routingKey;
    private String payloadJson;
    private String status;
    private Integer retryCount;
    private java.time.LocalDateTime nextRetryAt;
    private java.time.LocalDateTime sentAt;
    private String lastError;
"""),
}

for name, (table, fields) in dos.items():
    w(f"infrastructure/persistence/dataobject/{name}.java", f"""
package com.novaplay.module.social.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("{table}")
public class {name} extends BaseEntity {{
{fields}
}}
""")
    mapper = name.replace("DO", "Mapper")
    w(f"infrastructure/persistence/mapper/{mapper}.java", f"""
package com.novaplay.module.social.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.social.infrastructure.persistence.dataobject.{name};
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface {mapper} extends BaseMapper<{name}> {{
}}
""")

# Converter - large but essential
w("infrastructure/converter/SocialPersistenceConverter.java", r"""
package com.novaplay.module.social.infrastructure.converter;

import com.novaplay.module.social.domain.enums.*;
import com.novaplay.module.social.domain.model.*;
import com.novaplay.module.social.domain.model.vo.*;
import com.novaplay.module.social.infrastructure.persistence.dataobject.*;
import java.util.ArrayList;
import java.util.List;

public final class SocialPersistenceConverter {
    private SocialPersistenceConverter() {}

    public static SocialPostDO toPostDO(Post p) {
        if (p == null) return null;
        SocialPostDO d = new SocialPostDO();
        d.setId(p.getId());
        d.setAuthorId(p.getAuthorId());
        d.setContent(p.getContent() == null ? null : p.getContent().getValue());
        d.setStatus(p.getStatus().name());
        d.setVisibility(p.getVisibility().name());
        d.setAuditStatus(p.getAuditStatus().name());
        d.setAuditTaskId(p.getAuditTaskId());
        d.setPublishedAt(p.getPublishedAt());
        if (p.getRelation() != null) {
            d.setGameId(p.getRelation().getGameId());
            d.setCompanionId(p.getRelation().getCompanionId());
            d.setStudioId(p.getRelation().getStudioId());
        }
        d.setCoverUrl(p.getCoverUrl());
        d.setLikeCount(p.getLikeCount());
        d.setCommentCount(p.getCommentCount());
        d.setFavoriteCount(p.getFavoriteCount());
        d.setShareCount(p.getShareCount());
        d.setViewCount(p.getViewCount());
        d.setIsDraft(p.isDraft() ? 1 : 0);
        d.setIpRegion(p.getIpRegion());
        d.setExtJson(p.getExtJson());
        d.setDeleted(p.isDeleted() ? 1 : 0);
        return d;
    }

    public static Post toPost(SocialPostDO d, List<PostMedia> media, List<PostTag> tags) {
        if (d == null) return null;
        return Post.builder()
                .id(d.getId()).authorId(d.getAuthorId())
                .content(d.getContent() == null ? null : ContentBody.of(d.getContent()))
                .status(PostStatus.from(d.getStatus()))
                .visibility(Visibility.from(d.getVisibility()))
                .auditStatus(AuditStatus.from(d.getAuditStatus()))
                .auditTaskId(d.getAuditTaskId()).publishedAt(d.getPublishedAt())
                .relation(PostRelation.of(d.getGameId(), d.getCompanionId(), d.getStudioId()))
                .coverUrl(d.getCoverUrl())
                .likeCount(nz(d.getLikeCount())).commentCount(nz(d.getCommentCount()))
                .favoriteCount(nz(d.getFavoriteCount())).shareCount(nz(d.getShareCount()))
                .viewCount(nz(d.getViewCount()))
                .draft(d.getIsDraft() != null && d.getIsDraft() == 1)
                .ipRegion(d.getIpRegion()).extJson(d.getExtJson())
                .deleted(d.getDeleted() != null && d.getDeleted() == 1)
                .media(media == null ? new ArrayList<>() : media)
                .tags(tags == null ? new ArrayList<>() : tags)
                .build();
    }

    public static SocialPostMediaDO toMediaDO(PostMedia m) {
        SocialPostMediaDO d = new SocialPostMediaDO();
        d.setId(m.getId()); d.setPostId(m.getPostId());
        d.setMediaType(m.getMediaType().name()); d.setOssFileId(m.getOssFileId());
        d.setMediaUrl(m.getMediaUrl()); d.setCoverUrl(m.getCoverUrl());
        d.setWidth(m.getWidth()); d.setHeight(m.getHeight()); d.setDurationMs(m.getDurationMs());
        d.setSortOrder(m.getSortOrder());
        d.setAuditStatus(m.getAuditStatus() == null ? AuditStatus.PENDING.name() : m.getAuditStatus().name());
        d.setDeleted(m.isDeleted() ? 1 : 0);
        return d;
    }

    public static PostMedia toMedia(SocialPostMediaDO d) {
        if (d == null) return null;
        return PostMedia.builder().id(d.getId()).postId(d.getPostId())
                .mediaType(MediaType.from(d.getMediaType())).ossFileId(d.getOssFileId())
                .mediaUrl(d.getMediaUrl()).coverUrl(d.getCoverUrl())
                .width(d.getWidth()).height(d.getHeight()).durationMs(d.getDurationMs())
                .sortOrder(d.getSortOrder() == null ? 0 : d.getSortOrder())
                .auditStatus(AuditStatus.from(d.getAuditStatus()))
                .deleted(d.getDeleted() != null && d.getDeleted() == 1).build();
    }

    public static SocialPostCommentDO toCommentDO(Comment c) {
        SocialPostCommentDO d = new SocialPostCommentDO();
        d.setId(c.getId()); d.setPostId(c.getPostId()); d.setUserId(c.getUserId());
        d.setContent(c.getContent().getValue()); d.setParentId(c.getParentId());
        d.setRootId(c.getRootId()); d.setReplyToUserId(c.getReplyToUserId());
        d.setStatus(c.getStatus().name()); d.setLikeCount(c.getLikeCount());
        d.setReplyCount(c.getReplyCount()); d.setIpRegion(c.getIpRegion());
        d.setDeleted(c.isDeleted() ? 1 : 0);
        return d;
    }

    public static Comment toComment(SocialPostCommentDO d) {
        if (d == null) return null;
        return Comment.builder().id(d.getId()).postId(d.getPostId()).userId(d.getUserId())
                .content(ContentBody.of(d.getContent())).parentId(d.getParentId()).rootId(d.getRootId())
                .replyToUserId(d.getReplyToUserId()).status(CommentStatus.from(d.getStatus()))
                .likeCount(nz(d.getLikeCount())).replyCount(nz(d.getReplyCount()))
                .ipRegion(d.getIpRegion()).deleted(d.getDeleted() != null && d.getDeleted() == 1).build();
    }

    public static SocialPostLikeDO toLikeDO(Like l) {
        SocialPostLikeDO d = new SocialPostLikeDO();
        d.setId(l.getId()); d.setUserId(l.getUserId());
        d.setTargetType(l.getTarget().getTargetType().name());
        d.setTargetId(l.getTarget().getTargetId());
        d.setStatus(l.isActive() ? 1 : 0);
        d.setDeleted(l.isDeleted() ? 1 : 0);
        return d;
    }

    public static Like toLike(SocialPostLikeDO d) {
        if (d == null) return null;
        return Like.builder().id(d.getId()).userId(d.getUserId())
                .target(TargetRef.of(d.getTargetType(), d.getTargetId()))
                .active(d.getStatus() != null && d.getStatus() == 1)
                .deleted(d.getDeleted() != null && d.getDeleted() == 1).build();
    }

    public static SocialFavoriteDO toFavoriteDO(Favorite f) {
        SocialFavoriteDO d = new SocialFavoriteDO();
        d.setId(f.getId()); d.setUserId(f.getUserId()); d.setPostId(f.getPostId());
        d.setFavoritedAt(f.getFavoritedAt()); d.setDeleted(f.isDeleted() ? 1 : 0);
        return d;
    }

    public static Favorite toFavorite(SocialFavoriteDO d) {
        if (d == null) return null;
        return Favorite.builder().id(d.getId()).userId(d.getUserId()).postId(d.getPostId())
                .favoritedAt(d.getFavoritedAt()).deleted(d.getDeleted() != null && d.getDeleted() == 1).build();
    }

    public static SocialFollowDO toFollowDO(Follow f) {
        SocialFollowDO d = new SocialFollowDO();
        d.setId(f.getId()); d.setFollowerId(f.getFollowerId());
        d.setFollowType(f.getTarget().getFollowType().name());
        d.setFollowTargetId(f.getTarget().getTargetId());
        d.setIsMutual(f.isMutual() ? 1 : 0); d.setFollowedAt(f.getFollowedAt());
        d.setDeleted(f.isDeleted() ? 1 : 0);
        return d;
    }

    public static Follow toFollow(SocialFollowDO d) {
        if (d == null) return null;
        return Follow.builder().id(d.getId()).followerId(d.getFollowerId())
                .target(FollowTarget.of(d.getFollowType(), d.getFollowTargetId()))
                .mutual(d.getIsMutual() != null && d.getIsMutual() == 1)
                .followedAt(d.getFollowedAt()).deleted(d.getDeleted() != null && d.getDeleted() == 1).build();
    }

    public static SocialTopicDO toTopicDO(Topic t) {
        SocialTopicDO d = new SocialTopicDO();
        d.setId(t.getId()); d.setTopicCode(t.getTopicCode()); d.setName(t.getName());
        d.setDescription(t.getDescription()); d.setCoverUrl(t.getCoverUrl());
        d.setStatus(t.getStatus().name()); d.setHotFlag(t.isHotFlag() ? 1 : 0);
        d.setSortOrder(t.getSortOrder().getValue()); d.setPostCount(t.getPostCount());
        d.setHeatScore(t.getHeatScore()); d.setDeleted(t.isDeleted() ? 1 : 0);
        return d;
    }

    public static Topic toTopic(SocialTopicDO d) {
        if (d == null) return null;
        return Topic.builder().id(d.getId()).topicCode(d.getTopicCode()).name(d.getName())
                .description(d.getDescription()).coverUrl(d.getCoverUrl())
                .status(TopicStatus.from(d.getStatus()))
                .hotFlag(d.getHotFlag() != null && d.getHotFlag() == 1)
                .sortOrder(SortOrder.of(d.getSortOrder()))
                .postCount(nz(d.getPostCount())).heatScore(nz(d.getHeatScore()))
                .deleted(d.getDeleted() != null && d.getDeleted() == 1).build();
    }

    public static SocialFeedProjectionDO toFeedDO(FeedItem f) {
        SocialFeedProjectionDO d = new SocialFeedProjectionDO();
        d.setId(f.getId()); d.setFeedType(f.getFeedType().name()); d.setOwnerId(f.getOwnerId());
        d.setPostId(f.getPostId()); d.setAuthorId(f.getAuthorId()); d.setScore(f.getScore());
        d.setPublishedAt(f.getPublishedAt()); d.setExtJson(f.getExtJson());
        d.setDeleted(f.isDeleted() ? 1 : 0);
        return d;
    }

    public static FeedItem toFeed(SocialFeedProjectionDO d) {
        if (d == null) return null;
        return FeedItem.builder().id(d.getId()).feedType(FeedType.from(d.getFeedType()))
                .ownerId(d.getOwnerId()).postId(d.getPostId()).authorId(d.getAuthorId())
                .score(nz(d.getScore())).publishedAt(d.getPublishedAt()).extJson(d.getExtJson())
                .deleted(d.getDeleted() != null && d.getDeleted() == 1).build();
    }

    public static SocialOutboxEventDO toOutboxDO(SocialOutboxEvent e) {
        SocialOutboxEventDO d = new SocialOutboxEventDO();
        d.setId(e.getId()); d.setEventId(e.getEventId()); d.setEventType(e.getEventType());
        d.setRoutingKey(e.getRoutingKey()); d.setPayloadJson(e.getPayloadJson());
        d.setStatus(e.getStatus().name()); d.setRetryCount(e.getRetryCount());
        d.setNextRetryAt(e.getNextRetryAt()); d.setSentAt(e.getSentAt()); d.setLastError(e.getLastError());
        return d;
    }

    public static SocialOutboxEvent toOutbox(SocialOutboxEventDO d) {
        if (d == null) return null;
        return SocialOutboxEvent.builder().id(d.getId()).eventId(d.getEventId()).eventType(d.getEventType())
                .routingKey(d.getRoutingKey()).payloadJson(d.getPayloadJson())
                .status(OutboxStatus.from(d.getStatus()))
                .retryCount(d.getRetryCount() == null ? 0 : d.getRetryCount())
                .nextRetryAt(d.getNextRetryAt()).sentAt(d.getSentAt()).lastError(d.getLastError()).build();
    }

    private static long nz(Long v) { return v == null ? 0L : v; }
}
""")

# Repository impls - compact but complete
w("infrastructure/persistence/repository/PostRepositoryImpl.java", """
package com.novaplay.module.social.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.social.domain.enums.PostStatus;
import com.novaplay.module.social.domain.model.*;
import com.novaplay.module.social.domain.repository.PostRepository;
import com.novaplay.module.social.domain.repository.TopicRelationRepository;
import com.novaplay.module.social.infrastructure.converter.SocialPersistenceConverter;
import com.novaplay.module.social.infrastructure.persistence.dataobject.SocialPostDO;
import com.novaplay.module.social.infrastructure.persistence.dataobject.SocialPostMediaDO;
import com.novaplay.module.social.infrastructure.persistence.mapper.SocialPostMapper;
import com.novaplay.module.social.infrastructure.persistence.mapper.SocialPostMediaMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@Profile("!standalone")
@ConditionalOnBean(DataSource.class)
@RequiredArgsConstructor
public class PostRepositoryImpl implements PostRepository {
    private final SocialPostMapper postMapper;
    private final SocialPostMediaMapper mediaMapper;
    private final TopicRelationRepository topicRelationRepository;

    @Override public Optional<Post> findById(Long id) {
        SocialPostDO row = postMapper.selectById(id);
        if (row == null) return Optional.empty();
        return Optional.of(load(row));
    }

    @Override public List<Post> findByAuthor(Long authorId, String status, int offset, int limit) {
        var q = Wrappers.lambdaQuery(SocialPostDO.class).eq(SocialPostDO::getAuthorId, authorId).eq(SocialPostDO::getDeleted, 0);
        if (status != null) q.eq(SocialPostDO::getStatus, status);
        q.orderByDesc(SocialPostDO::getPublishedAt, SocialPostDO::getId).last("LIMIT " + offset + "," + limit);
        return postMapper.selectList(q).stream().map(this::load).collect(Collectors.toList());
    }

    @Override public long countByAuthor(Long authorId, String status) {
        var q = Wrappers.lambdaQuery(SocialPostDO.class).eq(SocialPostDO::getAuthorId, authorId).eq(SocialPostDO::getDeleted, 0);
        if (status != null) q.eq(SocialPostDO::getStatus, status);
        return postMapper.selectCount(q);
    }

    @Override public List<Post> findPublished(Long topicId, String visibility, int offset, int limit) {
        if (topicId != null) {
            List<Long> postIds = topicRelationRepository.findPostIdsByTopic(topicId, offset, limit);
            return postIds.stream().map(this::findById).flatMap(Optional::stream)
                    .filter(p -> p.getStatus() == PostStatus.PUBLISHED).collect(Collectors.toList());
        }
        var q = Wrappers.lambdaQuery(SocialPostDO.class)
                .eq(SocialPostDO::getStatus, PostStatus.PUBLISHED.name()).eq(SocialPostDO::getDeleted, 0);
        if (visibility != null) q.eq(SocialPostDO::getVisibility, visibility);
        q.orderByDesc(SocialPostDO::getPublishedAt, SocialPostDO::getId).last("LIMIT " + offset + "," + limit);
        return postMapper.selectList(q).stream().map(this::load).collect(Collectors.toList());
    }

    @Override public long countPublished(Long topicId, String visibility) {
        if (topicId != null) return topicRelationRepository.countPostsByTopic(topicId);
        var q = Wrappers.lambdaQuery(SocialPostDO.class)
                .eq(SocialPostDO::getStatus, PostStatus.PUBLISHED.name()).eq(SocialPostDO::getDeleted, 0);
        if (visibility != null) q.eq(SocialPostDO::getVisibility, visibility);
        return postMapper.selectCount(q);
    }

    @Override public Post save(Post post) {
        SocialPostDO row = SocialPersistenceConverter.toPostDO(post);
        postMapper.insert(row);
        persistChildren(row.getId(), post);
        return findById(row.getId()).orElseThrow();
    }

    @Override public void update(Post post) {
        postMapper.updateById(SocialPersistenceConverter.toPostDO(post));
        mediaMapper.delete(Wrappers.lambdaQuery(SocialPostMediaDO.class).eq(SocialPostMediaDO::getPostId, post.getId()));
        persistChildren(post.getId(), post);
    }

    private void persistChildren(Long postId, Post post) {
        if (post.getMedia() != null) {
            int i = 0;
            for (PostMedia m : post.getMedia()) {
                SocialPostMediaDO md = SocialPersistenceConverter.toMediaDO(
                        PostMedia.builder().postId(postId).mediaType(m.getMediaType()).ossFileId(m.getOssFileId())
                                .mediaUrl(m.getMediaUrl()).coverUrl(m.getCoverUrl()).width(m.getWidth())
                                .height(m.getHeight()).durationMs(m.getDurationMs()).sortOrder(i++)
                                .auditStatus(m.getAuditStatus()).deleted(false).build());
                mediaMapper.insert(md);
            }
        }
        List<Long> topicIds = post.getTags() == null ? List.of() :
                post.getTags().stream().map(PostTag::getTopicId).toList();
        topicRelationRepository.replaceRelations(postId, topicIds);
    }

    private Post load(SocialPostDO row) {
        List<PostMedia> media = mediaMapper.selectList(Wrappers.lambdaQuery(SocialPostMediaDO.class)
                        .eq(SocialPostMediaDO::getPostId, row.getId()).eq(SocialPostMediaDO::getDeleted, 0)
                        .orderByAsc(SocialPostMediaDO::getSortOrder))
                .stream().map(SocialPersistenceConverter::toMedia).toList();
        List<PostTag> tags = topicRelationRepository.findTopicIdsByPost(row.getId()).stream()
                .map(tid -> PostTag.builder().postId(row.getId()).topicId(tid).deleted(false).build()).toList();
        return SocialPersistenceConverter.toPost(row, media, tags);
    }
}
""")

def simple_repo(name, do_name, mapper_name, methods_body):
    w(f"infrastructure/persistence/repository/{name}Impl.java", f"""
package com.novaplay.module.social.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.social.domain.model.*;
import com.novaplay.module.social.domain.repository.{name};
import com.novaplay.module.social.infrastructure.converter.SocialPersistenceConverter;
import com.novaplay.module.social.infrastructure.persistence.dataobject.{do_name};
import com.novaplay.module.social.infrastructure.persistence.mapper.{mapper_name};
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
@Profile("!standalone")
@ConditionalOnBean(DataSource.class)
@RequiredArgsConstructor
public class {name}Impl implements {name} {{
    private final {mapper_name} mapper;
{methods_body}
}}
""")

simple_repo("CommentRepository", "SocialPostCommentDO", "SocialPostCommentMapper", """
    @Override public Optional<Comment> findById(Long id) {
        return Optional.ofNullable(SocialPersistenceConverter.toComment(mapper.selectById(id)));
    }
    @Override public List<Comment> findByPost(Long postId, int offset, int limit) {
        return mapper.selectList(Wrappers.lambdaQuery(SocialPostCommentDO.class)
                .eq(SocialPostCommentDO::getPostId, postId).eq(SocialPostCommentDO::getDeleted, 0)
                .orderByAsc(SocialPostCommentDO::getCreateTime).last("LIMIT " + offset + "," + limit))
                .stream().map(SocialPersistenceConverter::toComment).toList();
    }
    @Override public long countByPost(Long postId) {
        return mapper.selectCount(Wrappers.lambdaQuery(SocialPostCommentDO.class)
                .eq(SocialPostCommentDO::getPostId, postId).eq(SocialPostCommentDO::getDeleted, 0));
    }
    @Override public Comment save(Comment comment) {
        SocialPostCommentDO row = SocialPersistenceConverter.toCommentDO(comment);
        mapper.insert(row);
        return SocialPersistenceConverter.toComment(row);
    }
    @Override public void update(Comment comment) { mapper.updateById(SocialPersistenceConverter.toCommentDO(comment)); }
""")

simple_repo("LikeRepository", "SocialPostLikeDO", "SocialPostLikeMapper", """
    @Override public Optional<Like> findById(Long id) {
        return Optional.ofNullable(SocialPersistenceConverter.toLike(mapper.selectById(id)));
    }
    @Override public Optional<Like> findByUserAndTarget(Long userId, String targetType, Long targetId) {
        return Optional.ofNullable(SocialPersistenceConverter.toLike(mapper.selectOne(Wrappers.lambdaQuery(SocialPostLikeDO.class)
                .eq(SocialPostLikeDO::getUserId, userId).eq(SocialPostLikeDO::getTargetType, targetType)
                .eq(SocialPostLikeDO::getTargetId, targetId).last("LIMIT 1"))));
    }
    @Override public boolean existsActive(Long userId, String targetType, Long targetId) {
        return mapper.selectCount(Wrappers.lambdaQuery(SocialPostLikeDO.class)
                .eq(SocialPostLikeDO::getUserId, userId).eq(SocialPostLikeDO::getTargetType, targetType)
                .eq(SocialPostLikeDO::getTargetId, targetId).eq(SocialPostLikeDO::getStatus, 1)
                .eq(SocialPostLikeDO::getDeleted, 0)) > 0;
    }
    @Override public Like save(Like like) {
        SocialPostLikeDO row = SocialPersistenceConverter.toLikeDO(like);
        mapper.insert(row);
        return SocialPersistenceConverter.toLike(row);
    }
    @Override public void update(Like like) { mapper.updateById(SocialPersistenceConverter.toLikeDO(like)); }
    @Override public long countByTarget(String targetType, Long targetId) {
        return mapper.selectCount(Wrappers.lambdaQuery(SocialPostLikeDO.class)
                .eq(SocialPostLikeDO::getTargetType, targetType).eq(SocialPostLikeDO::getTargetId, targetId)
                .eq(SocialPostLikeDO::getStatus, 1).eq(SocialPostLikeDO::getDeleted, 0));
    }
""")

simple_repo("FavoriteRepository", "SocialFavoriteDO", "SocialFavoriteMapper", """
    @Override public Optional<Favorite> findById(Long id) {
        return Optional.ofNullable(SocialPersistenceConverter.toFavorite(mapper.selectById(id)));
    }
    @Override public Optional<Favorite> findByUserAndPost(Long userId, Long postId) {
        return Optional.ofNullable(SocialPersistenceConverter.toFavorite(mapper.selectOne(Wrappers.lambdaQuery(SocialFavoriteDO.class)
                .eq(SocialFavoriteDO::getUserId, userId).eq(SocialFavoriteDO::getPostId, postId).last("LIMIT 1"))));
    }
    @Override public boolean exists(Long userId, Long postId) {
        return mapper.selectCount(Wrappers.lambdaQuery(SocialFavoriteDO.class)
                .eq(SocialFavoriteDO::getUserId, userId).eq(SocialFavoriteDO::getPostId, postId)
                .eq(SocialFavoriteDO::getDeleted, 0)) > 0;
    }
    @Override public List<Favorite> findByUser(Long userId, int offset, int limit) {
        return mapper.selectList(Wrappers.lambdaQuery(SocialFavoriteDO.class)
                .eq(SocialFavoriteDO::getUserId, userId).eq(SocialFavoriteDO::getDeleted, 0)
                .orderByDesc(SocialFavoriteDO::getFavoritedAt).last("LIMIT " + offset + "," + limit))
                .stream().map(SocialPersistenceConverter::toFavorite).toList();
    }
    @Override public long countByUser(Long userId) {
        return mapper.selectCount(Wrappers.lambdaQuery(SocialFavoriteDO.class)
                .eq(SocialFavoriteDO::getUserId, userId).eq(SocialFavoriteDO::getDeleted, 0));
    }
    @Override public Favorite save(Favorite favorite) {
        SocialFavoriteDO row = SocialPersistenceConverter.toFavoriteDO(favorite);
        mapper.insert(row);
        return SocialPersistenceConverter.toFavorite(row);
    }
    @Override public void update(Favorite favorite) { mapper.updateById(SocialPersistenceConverter.toFavoriteDO(favorite)); }
""")

simple_repo("FollowRepository", "SocialFollowDO", "SocialFollowMapper", """
    @Override public Optional<Follow> findById(Long id) {
        return Optional.ofNullable(SocialPersistenceConverter.toFollow(mapper.selectById(id)));
    }
    @Override public Optional<Follow> findPair(Long followerId, String followType, Long targetId) {
        return Optional.ofNullable(SocialPersistenceConverter.toFollow(mapper.selectOne(Wrappers.lambdaQuery(SocialFollowDO.class)
                .eq(SocialFollowDO::getFollowerId, followerId).eq(SocialFollowDO::getFollowType, followType)
                .eq(SocialFollowDO::getFollowTargetId, targetId).last("LIMIT 1"))));
    }
    @Override public boolean exists(Long followerId, String followType, Long targetId) {
        return mapper.selectCount(Wrappers.lambdaQuery(SocialFollowDO.class)
                .eq(SocialFollowDO::getFollowerId, followerId).eq(SocialFollowDO::getFollowType, followType)
                .eq(SocialFollowDO::getFollowTargetId, targetId).eq(SocialFollowDO::getDeleted, 0)) > 0;
    }
    @Override public List<Follow> findFollowers(String followType, Long targetId, int offset, int limit) {
        return mapper.selectList(Wrappers.lambdaQuery(SocialFollowDO.class)
                .eq(SocialFollowDO::getFollowType, followType).eq(SocialFollowDO::getFollowTargetId, targetId)
                .eq(SocialFollowDO::getDeleted, 0).orderByDesc(SocialFollowDO::getFollowedAt)
                .last("LIMIT " + offset + "," + limit))
                .stream().map(SocialPersistenceConverter::toFollow).toList();
    }
    @Override public long countFollowers(String followType, Long targetId) {
        return mapper.selectCount(Wrappers.lambdaQuery(SocialFollowDO.class)
                .eq(SocialFollowDO::getFollowType, followType).eq(SocialFollowDO::getFollowTargetId, targetId)
                .eq(SocialFollowDO::getDeleted, 0));
    }
    @Override public List<Follow> findFollowing(Long followerId, String followType, int offset, int limit) {
        var q = Wrappers.lambdaQuery(SocialFollowDO.class)
                .eq(SocialFollowDO::getFollowerId, followerId).eq(SocialFollowDO::getDeleted, 0);
        if (followType != null) q.eq(SocialFollowDO::getFollowType, followType);
        q.orderByDesc(SocialFollowDO::getFollowedAt).last("LIMIT " + offset + "," + limit);
        return mapper.selectList(q).stream().map(SocialPersistenceConverter::toFollow).toList();
    }
    @Override public long countFollowing(Long followerId, String followType) {
        var q = Wrappers.lambdaQuery(SocialFollowDO.class)
                .eq(SocialFollowDO::getFollowerId, followerId).eq(SocialFollowDO::getDeleted, 0);
        if (followType != null) q.eq(SocialFollowDO::getFollowType, followType);
        return mapper.selectCount(q);
    }
    @Override public Follow save(Follow follow) {
        SocialFollowDO row = SocialPersistenceConverter.toFollowDO(follow);
        mapper.insert(row);
        return SocialPersistenceConverter.toFollow(row);
    }
    @Override public void update(Follow follow) { mapper.updateById(SocialPersistenceConverter.toFollowDO(follow)); }
""")

simple_repo("TopicRepository", "SocialTopicDO", "SocialTopicMapper", """
    @Override public Optional<Topic> findById(Long id) {
        return Optional.ofNullable(SocialPersistenceConverter.toTopic(mapper.selectById(id)));
    }
    @Override public Optional<Topic> findByCode(String topicCode) {
        return Optional.ofNullable(SocialPersistenceConverter.toTopic(mapper.selectOne(Wrappers.lambdaQuery(SocialTopicDO.class)
                .eq(SocialTopicDO::getTopicCode, topicCode).eq(SocialTopicDO::getDeleted, 0).last("LIMIT 1"))));
    }
    @Override public boolean existsByCode(String topicCode) {
        return mapper.selectCount(Wrappers.lambdaQuery(SocialTopicDO.class)
                .eq(SocialTopicDO::getTopicCode, topicCode).eq(SocialTopicDO::getDeleted, 0)) > 0;
    }
    @Override public List<Topic> findHot(int limit) {
        return mapper.selectList(Wrappers.lambdaQuery(SocialTopicDO.class)
                .eq(SocialTopicDO::getStatus, "ONLINE").eq(SocialTopicDO::getHotFlag, 1)
                .eq(SocialTopicDO::getDeleted, 0).orderByAsc(SocialTopicDO::getSortOrder)
                .orderByDesc(SocialTopicDO::getHeatScore).last("LIMIT " + limit))
                .stream().map(SocialPersistenceConverter::toTopic).toList();
    }
    @Override public List<Topic> findByStatus(String status, int offset, int limit) {
        var q = Wrappers.lambdaQuery(SocialTopicDO.class).eq(SocialTopicDO::getDeleted, 0);
        if (status != null) q.eq(SocialTopicDO::getStatus, status);
        q.orderByAsc(SocialTopicDO::getSortOrder).last("LIMIT " + offset + "," + limit);
        return mapper.selectList(q).stream().map(SocialPersistenceConverter::toTopic).toList();
    }
    @Override public long countByStatus(String status) {
        var q = Wrappers.lambdaQuery(SocialTopicDO.class).eq(SocialTopicDO::getDeleted, 0);
        if (status != null) q.eq(SocialTopicDO::getStatus, status);
        return mapper.selectCount(q);
    }
    @Override public Topic save(Topic topic) {
        SocialTopicDO row = SocialPersistenceConverter.toTopicDO(topic);
        mapper.insert(row);
        return SocialPersistenceConverter.toTopic(row);
    }
    @Override public void update(Topic topic) { mapper.updateById(SocialPersistenceConverter.toTopicDO(topic)); }
""")

simple_repo("FeedProjectionRepository", "SocialFeedProjectionDO", "SocialFeedProjectionMapper", """
    @Override public Optional<FeedItem> findByKey(String feedType, Long ownerId, Long postId) {
        return Optional.ofNullable(SocialPersistenceConverter.toFeed(mapper.selectOne(Wrappers.lambdaQuery(SocialFeedProjectionDO.class)
                .eq(SocialFeedProjectionDO::getFeedType, feedType).eq(SocialFeedProjectionDO::getOwnerId, ownerId)
                .eq(SocialFeedProjectionDO::getPostId, postId).eq(SocialFeedProjectionDO::getDeleted, 0).last("LIMIT 1"))));
    }
    @Override public List<FeedItem> findFeed(String feedType, Long ownerId, Long cursorScore, int limit) {
        var q = Wrappers.lambdaQuery(SocialFeedProjectionDO.class)
                .eq(SocialFeedProjectionDO::getFeedType, feedType).eq(SocialFeedProjectionDO::getOwnerId, ownerId)
                .eq(SocialFeedProjectionDO::getDeleted, 0);
        if (cursorScore != null) q.lt(SocialFeedProjectionDO::getScore, cursorScore);
        q.orderByDesc(SocialFeedProjectionDO::getScore, SocialFeedProjectionDO::getPublishedAt).last("LIMIT " + limit);
        return mapper.selectList(q).stream().map(SocialPersistenceConverter::toFeed).toList();
    }
    @Override public FeedItem upsert(FeedItem item) {
        Optional<FeedItem> existing = findByKey(item.getFeedType().name(), item.getOwnerId(), item.getPostId());
        if (existing.isPresent()) {
            FeedItem cur = existing.get();
            cur.updateScore(item.getScore());
            mapper.updateById(SocialPersistenceConverter.toFeedDO(FeedItem.builder()
                    .id(cur.getId()).feedType(item.getFeedType()).ownerId(item.getOwnerId())
                    .postId(item.getPostId()).authorId(item.getAuthorId()).score(item.getScore())
                    .publishedAt(item.getPublishedAt()).extJson(item.getExtJson()).deleted(false).build()));
            return findByKey(item.getFeedType().name(), item.getOwnerId(), item.getPostId()).orElse(item);
        }
        SocialFeedProjectionDO row = SocialPersistenceConverter.toFeedDO(item);
        mapper.insert(row);
        return SocialPersistenceConverter.toFeed(row);
    }
    @Override public void deleteByKey(String feedType, Long ownerId, Long postId) {
        findByKey(feedType, ownerId, postId).ifPresent(item -> {
            item.markDeleted();
            mapper.updateById(SocialPersistenceConverter.toFeedDO(item));
        });
    }
    @Override public void deleteByPost(Long postId) {
        List<SocialFeedProjectionDO> rows = mapper.selectList(Wrappers.lambdaQuery(SocialFeedProjectionDO.class)
                .eq(SocialFeedProjectionDO::getPostId, postId).eq(SocialFeedProjectionDO::getDeleted, 0));
        for (SocialFeedProjectionDO row : rows) {
            row.setDeleted(1);
            mapper.updateById(row);
        }
    }
""")

simple_repo("OutboxRepository", "SocialOutboxEventDO", "SocialOutboxEventMapper", """
    @Override public SocialOutboxEvent save(SocialOutboxEvent event) {
        SocialOutboxEventDO row = SocialPersistenceConverter.toOutboxDO(event);
        mapper.insert(row);
        return SocialOutboxEvent.builder().id(row.getId()).eventId(event.getEventId())
                .eventType(event.getEventType()).routingKey(event.getRoutingKey())
                .payloadJson(event.getPayloadJson()).status(event.getStatus())
                .retryCount(event.getRetryCount()).nextRetryAt(event.getNextRetryAt()).build();
    }
    @Override public void update(SocialOutboxEvent event) {
        mapper.updateById(SocialPersistenceConverter.toOutboxDO(event));
    }
    @Override public List<SocialOutboxEvent> findPending(LocalDateTime before, int limit) {
        return mapper.selectList(Wrappers.lambdaQuery(SocialOutboxEventDO.class)
                .eq(SocialOutboxEventDO::getStatus, "PENDING")
                .and(w -> w.isNull(SocialOutboxEventDO::getNextRetryAt).or().le(SocialOutboxEventDO::getNextRetryAt, before))
                .orderByAsc(SocialOutboxEventDO::getCreateTime).last("LIMIT " + limit))
                .stream().map(SocialPersistenceConverter::toOutbox).toList();
    }
""")

w("infrastructure/persistence/repository/TopicRelationRepositoryImpl.java", """
package com.novaplay.module.social.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.social.domain.repository.TopicRelationRepository;
import com.novaplay.module.social.infrastructure.persistence.dataobject.SocialTopicRelationDO;
import com.novaplay.module.social.infrastructure.persistence.mapper.SocialTopicRelationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.util.List;

@Repository
@Profile("!standalone")
@ConditionalOnBean(DataSource.class)
@RequiredArgsConstructor
public class TopicRelationRepositoryImpl implements TopicRelationRepository {
    private final SocialTopicRelationMapper mapper;

    @Override public void replaceRelations(Long postId, List<Long> topicIds) {
        mapper.delete(Wrappers.lambdaQuery(SocialTopicRelationDO.class).eq(SocialTopicRelationDO::getPostId, postId));
        if (topicIds == null) return;
        for (Long topicId : topicIds) {
            SocialTopicRelationDO row = new SocialTopicRelationDO();
            row.setPostId(postId); row.setTopicId(topicId);
            mapper.insert(row);
        }
    }

    @Override public List<Long> findTopicIdsByPost(Long postId) {
        return mapper.selectList(Wrappers.lambdaQuery(SocialTopicRelationDO.class)
                .eq(SocialTopicRelationDO::getPostId, postId).eq(SocialTopicRelationDO::getDeleted, 0))
                .stream().map(SocialTopicRelationDO::getTopicId).toList();
    }

    @Override public List<Long> findPostIdsByTopic(Long topicId, int offset, int limit) {
        return mapper.selectList(Wrappers.lambdaQuery(SocialTopicRelationDO.class)
                .eq(SocialTopicRelationDO::getTopicId, topicId).eq(SocialTopicRelationDO::getDeleted, 0)
                .orderByDesc(SocialTopicRelationDO::getId).last("LIMIT " + offset + "," + limit))
                .stream().map(SocialTopicRelationDO::getPostId).toList();
    }

    @Override public long countPostsByTopic(Long topicId) {
        return mapper.selectCount(Wrappers.lambdaQuery(SocialTopicRelationDO.class)
                .eq(SocialTopicRelationDO::getTopicId, topicId).eq(SocialTopicRelationDO::getDeleted, 0));
    }
}
""")

print("infra persistence done")
