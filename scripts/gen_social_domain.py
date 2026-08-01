#!/usr/bin/env python3
"""Generate Social Domain domain layer."""
from pathlib import Path

BIZ = Path(r"E:\code\NovaPlay\novaplay-services\novaplay-modules\novaplay-module-social\novaplay-module-social-biz\src\main\java\com\novaplay\module\social")

def w(rel, content):
    p = BIZ / rel
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(content.strip() + "\n", encoding="utf-8")
    print(rel)

# Enums
enums = {
    "PostStatus": ["DRAFT", "PENDING_AUDIT", "PUBLISHED", "REJECTED", "HIDDEN", "DELETED"],
    "Visibility": ["PUBLIC", "FOLLOWERS", "PRIVATE"],
    "AuditStatus": ["PENDING", "APPROVED", "REJECTED"],
    "CommentStatus": ["NORMAL", "DELETED", "HIDDEN"],
    "TargetType": ["POST", "COMMENT"],
    "FollowType": ["USER", "COMPANION", "STUDIO"],
    "FeedType": ["FOLLOWING", "HOT", "LATEST", "MY"],
    "TopicStatus": ["ONLINE", "OFFLINE"],
    "MediaType": ["IMAGE", "VIDEO", "VOICE"],
    "OutboxStatus": ["PENDING", "SENT", "FAILED"],
}
for name, values in enums.items():
    vals = ",\n    ".join(values) + ";"
    w(f"domain/enums/{name}.java", f"""
package com.novaplay.module.social.domain.enums;

public enum {name} {{
    {vals}

    public static {name} from(String value) {{
        if (value == null || value.isBlank()) {{
            return values()[0];
        }}
        return {name}.valueOf(value);
    }}
}}
""")

w("domain/enums/SocialErrorCode.java", """
package com.novaplay.module.social.domain.enums;

import com.novaplay.common.enums.ErrorCode;

public enum SocialErrorCode implements ErrorCode {
    POST_NOT_FOUND(102101, "动态不存在"),
    INVALID_POST_STATUS(102102, "动态状态不允许该操作"),
    COMMENT_NOT_FOUND(102103, "评论不存在"),
    INVALID_COMMENT_STATUS(102104, "评论状态不允许该操作"),
    LIKE_NOT_FOUND(102105, "点赞记录不存在"),
    FAVORITE_NOT_FOUND(102106, "收藏不存在"),
    FOLLOW_NOT_FOUND(102107, "关注关系不存在"),
    TOPIC_NOT_FOUND(102108, "话题不存在"),
    DUPLICATE_TOPIC_CODE(102109, "话题编码已存在"),
    INVALID_TOPIC_STATUS(102110, "话题状态不允许该操作"),
    PERMISSION_DENIED(102111, "无权操作"),
    INVALID_TARGET_TYPE(102112, "无效的目标类型"),
    INVALID_FOLLOW_TYPE(102113, "无效的关注类型"),
    INVALID_FEED_TYPE(102114, "无效的 Feed 类型"),
    CONTENT_EMPTY(102115, "内容不能为空"),
    GOVERNANCE_REPORT_UNAVAILABLE(102116, "治理域举报契约尚未支持 POST/COMMENT"),
    ALREADY_LIKED(102117, "已点赞"),
    ALREADY_FAVORITED(102118, "已收藏"),
    ALREADY_FOLLOWING(102119, "已关注");

    private final int code;
    private final String message;

    SocialErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override public int getCode() { return code; }
    @Override public String getMessage() { return message; }
}
""")

# VOs
w("domain/model/vo/ContentBody.java", """
package com.novaplay.module.social.domain.model.vo;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.social.domain.enums.SocialErrorCode;
import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode
public final class ContentBody {
    private final String value;

    private ContentBody(String value) { this.value = value; }

    public static ContentBody of(String value) {
        if (value == null || value.isBlank()) {
            throw new BusinessException(SocialErrorCode.CONTENT_EMPTY);
        }
        return new ContentBody(value.trim());
    }
}
""")

w("domain/model/vo/TargetRef.java", """
package com.novaplay.module.social.domain.model.vo;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.social.domain.enums.SocialErrorCode;
import com.novaplay.module.social.domain.enums.TargetType;
import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode
public final class TargetRef {
    private final TargetType targetType;
    private final Long targetId;

    private TargetRef(TargetType targetType, Long targetId) {
        this.targetType = targetType;
        this.targetId = targetId;
    }

    public static TargetRef of(String type, Long targetId) {
        if (targetId == null) {
            throw new BusinessException(SocialErrorCode.INVALID_TARGET_TYPE);
        }
        try {
            return new TargetRef(TargetType.valueOf(type), targetId);
        } catch (Exception ex) {
            throw new BusinessException(SocialErrorCode.INVALID_TARGET_TYPE);
        }
    }
}
""")

w("domain/model/vo/FollowTarget.java", """
package com.novaplay.module.social.domain.model.vo;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.social.domain.enums.FollowType;
import com.novaplay.module.social.domain.enums.SocialErrorCode;
import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode
public final class FollowTarget {
    private final FollowType followType;
    private final Long targetId;

    private FollowTarget(FollowType followType, Long targetId) {
        this.followType = followType;
        this.targetId = targetId;
    }

    public static FollowTarget of(String type, Long targetId) {
        if (targetId == null) {
            throw new BusinessException(SocialErrorCode.INVALID_FOLLOW_TYPE);
        }
        try {
            return new FollowTarget(FollowType.valueOf(type), targetId);
        } catch (Exception ex) {
            throw new BusinessException(SocialErrorCode.INVALID_FOLLOW_TYPE);
        }
    }
}
""")

w("domain/model/vo/SortOrder.java", """
package com.novaplay.module.social.domain.model.vo;

import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode
public final class SortOrder {
    private final int value;
    private SortOrder(int value) { this.value = value; }
    public static SortOrder of(Integer value) { return new SortOrder(value == null ? 0 : value); }
}
""")

# Entities inside Post
w("domain/model/PostMedia.java", """
package com.novaplay.module.social.domain.model;

import com.novaplay.module.social.domain.enums.AuditStatus;
import com.novaplay.module.social.domain.enums.MediaType;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PostMedia {
    private Long id;
    private Long postId;
    private MediaType mediaType;
    private Long ossFileId;
    private String mediaUrl;
    private String coverUrl;
    private Integer width;
    private Integer height;
    private Integer durationMs;
    private int sortOrder;
    private AuditStatus auditStatus;
    private boolean deleted;

    public void markDeleted() { this.deleted = true; }
}
""")

w("domain/model/PostTag.java", """
package com.novaplay.module.social.domain.model;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PostTag {
    private Long id;
    private Long postId;
    private Long topicId;
    private boolean deleted;

    public void markDeleted() { this.deleted = true; }
}
""")

w("domain/model/PostRelation.java", """
package com.novaplay.module.social.domain.model;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class PostRelation {
    private Long gameId;
    private Long companionId;
    private Long studioId;

    public static PostRelation of(Long gameId, Long companionId, Long studioId) {
        return PostRelation.builder().gameId(gameId).companionId(companionId).studioId(studioId).build();
    }
}
""")

w("domain/model/Reply.java", """
package com.novaplay.module.social.domain.model;

import lombok.Builder;
import lombok.Getter;

/** Reply is modeled as Comment with parentId; this entity captures reply metadata. */
@Getter
@Builder
public class Reply {
    private Long commentId;
    private Long parentId;
    private Long rootId;
    private Long replyToUserId;
}
""")

# Post Aggregate
w("domain/model/Post.java", """
package com.novaplay.module.social.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.social.domain.enums.AuditStatus;
import com.novaplay.module.social.domain.enums.PostStatus;
import com.novaplay.module.social.domain.enums.SocialErrorCode;
import com.novaplay.module.social.domain.enums.Visibility;
import com.novaplay.module.social.domain.model.vo.ContentBody;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Post {
    private Long id;
    private Long authorId;
    private ContentBody content;
    private PostStatus status;
    private Visibility visibility;
    private AuditStatus auditStatus;
    private Long auditTaskId;
    private LocalDateTime publishedAt;
    private PostRelation relation;
    private String coverUrl;
    private long likeCount;
    private long commentCount;
    private long favoriteCount;
    private long shareCount;
    private long viewCount;
    private boolean draft;
    private String ipRegion;
    private String extJson;
    private boolean deleted;
    @Builder.Default private List<PostMedia> media = new ArrayList<>();
    @Builder.Default private List<PostTag> tags = new ArrayList<>();

    public static Post createDraft(Long authorId, ContentBody content, Visibility visibility, PostRelation relation) {
        return Post.builder()
                .authorId(authorId)
                .content(content)
                .status(PostStatus.DRAFT)
                .visibility(visibility == null ? Visibility.PUBLIC : visibility)
                .auditStatus(AuditStatus.PENDING)
                .relation(relation == null ? PostRelation.of(null, null, null) : relation)
                .likeCount(0).commentCount(0).favoriteCount(0).shareCount(0).viewCount(0)
                .draft(true).deleted(false)
                .media(new ArrayList<>()).tags(new ArrayList<>())
                .build();
    }

    public void update(ContentBody content, Visibility visibility, PostRelation relation, String coverUrl) {
        assertMutable();
        if (content != null) this.content = content;
        if (visibility != null) this.visibility = visibility;
        if (relation != null) this.relation = relation;
        if (coverUrl != null) this.coverUrl = coverUrl;
    }

    public void attachMedia(List<PostMedia> items) {
        assertMutable();
        this.media = items == null ? new ArrayList<>() : new ArrayList<>(items);
    }

    public void bindTopics(List<Long> topicIds) {
        assertMutable();
        List<PostTag> next = new ArrayList<>();
        if (topicIds != null) {
            for (Long topicId : topicIds) {
                next.add(PostTag.builder().postId(id).topicId(topicId).deleted(false).build());
            }
        }
        this.tags = next;
    }

    public void submitAudit() {
        if (status != PostStatus.DRAFT && status != PostStatus.REJECTED) {
            throw new BusinessException(SocialErrorCode.INVALID_POST_STATUS);
        }
        status = PostStatus.PENDING_AUDIT;
        auditStatus = AuditStatus.PENDING;
        draft = false;
    }

    public void publish(LocalDateTime now) {
        if (status != PostStatus.PENDING_AUDIT && status != PostStatus.HIDDEN && status != PostStatus.DRAFT) {
            throw new BusinessException(SocialErrorCode.INVALID_POST_STATUS);
        }
        status = PostStatus.PUBLISHED;
        auditStatus = AuditStatus.APPROVED;
        publishedAt = now;
        draft = false;
    }

    public void hide() {
        if (status == PostStatus.DELETED) {
            throw new BusinessException(SocialErrorCode.INVALID_POST_STATUS);
        }
        status = PostStatus.HIDDEN;
    }

    public void delete() {
        status = PostStatus.DELETED;
        deleted = true;
    }

    public void increaseLike() { likeCount++; }
    public void decreaseLike() { if (likeCount > 0) likeCount--; }
    public void increaseComment() { commentCount++; }
    public void decreaseComment() { if (commentCount > 0) commentCount--; }
    public void increaseFavorite() { favoriteCount++; }
    public void decreaseFavorite() { if (favoriteCount > 0) favoriteCount--; }

    public boolean isPublishedPublic() {
        return status == PostStatus.PUBLISHED && visibility == Visibility.PUBLIC && !deleted;
    }

    private void assertMutable() {
        if (status == PostStatus.DELETED || deleted) {
            throw new BusinessException(SocialErrorCode.INVALID_POST_STATUS);
        }
    }
}
""")

w("domain/model/PostFactory.java", """
package com.novaplay.module.social.domain.model;

import com.novaplay.module.social.domain.enums.Visibility;
import com.novaplay.module.social.domain.model.vo.ContentBody;
import java.util.List;

public final class PostFactory {
    private PostFactory() {}

    public static Post create(Long authorId, String content, String visibility,
                              Long gameId, Long companionId, Long studioId,
                              List<PostMedia> media, List<Long> topicIds, boolean submitAudit) {
        Post post = Post.createDraft(authorId, ContentBody.of(content),
                visibility == null ? Visibility.PUBLIC : Visibility.from(visibility),
                PostRelation.of(gameId, companionId, studioId));
        post.attachMedia(media);
        post.bindTopics(topicIds);
        if (submitAudit) {
            post.submitAudit();
        }
        return post;
    }
}
""")

# Comment
w("domain/model/Comment.java", """
package com.novaplay.module.social.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.social.domain.enums.CommentStatus;
import com.novaplay.module.social.domain.enums.SocialErrorCode;
import com.novaplay.module.social.domain.model.vo.ContentBody;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Comment {
    private Long id;
    private Long postId;
    private Long userId;
    private ContentBody content;
    private Long parentId;
    private Long rootId;
    private Long replyToUserId;
    private CommentStatus status;
    private long likeCount;
    private long replyCount;
    private String ipRegion;
    private boolean deleted;

    public static Comment create(Long postId, Long userId, ContentBody content,
                                 Long parentId, Long rootId, Long replyToUserId) {
        return Comment.builder()
                .postId(postId).userId(userId).content(content)
                .parentId(parentId).rootId(rootId).replyToUserId(replyToUserId)
                .status(CommentStatus.NORMAL).likeCount(0).replyCount(0).deleted(false)
                .build();
    }

    public Reply asReply() {
        if (parentId == null) return null;
        return Reply.builder().commentId(id).parentId(parentId).rootId(rootId).replyToUserId(replyToUserId).build();
    }

    public void delete() {
        if (status == CommentStatus.DELETED) {
            throw new BusinessException(SocialErrorCode.INVALID_COMMENT_STATUS);
        }
        status = CommentStatus.DELETED;
        deleted = true;
    }

    public void hide() { status = CommentStatus.HIDDEN; }
    public void increaseLike() { likeCount++; }
    public void decreaseLike() { if (likeCount > 0) likeCount--; }
    public void increaseReply() { replyCount++; }
    public void decreaseReply() { if (replyCount > 0) replyCount--; }
}
""")

w("domain/model/CommentFactory.java", """
package com.novaplay.module.social.domain.model;

import com.novaplay.module.social.domain.model.vo.ContentBody;

public final class CommentFactory {
    private CommentFactory() {}

    public static Comment create(Long postId, Long userId, String content, Long parentId, Long rootId, Long replyToUserId) {
        Long resolvedRoot = parentId == null ? null : (rootId == null ? parentId : rootId);
        return Comment.create(postId, userId, ContentBody.of(content), parentId, resolvedRoot, replyToUserId);
    }
}
""")

# Like
w("domain/model/Like.java", """
package com.novaplay.module.social.domain.model;

import com.novaplay.module.social.domain.model.vo.TargetRef;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Like {
    private Long id;
    private Long userId;
    private TargetRef target;
    private boolean active;
    private boolean deleted;

    public static Like create(Long userId, TargetRef target) {
        return Like.builder().userId(userId).target(target).active(true).deleted(false).build();
    }

    public void like() { active = true; deleted = false; }
    public void unlike() { active = false; }
}
""")

w("domain/model/LikeFactory.java", """
package com.novaplay.module.social.domain.model;

import com.novaplay.module.social.domain.model.vo.TargetRef;

public final class LikeFactory {
    private LikeFactory() {}
    public static Like create(Long userId, String targetType, Long targetId) {
        return Like.create(userId, TargetRef.of(targetType, targetId));
    }
}
""")

# Favorite
w("domain/model/Favorite.java", """
package com.novaplay.module.social.domain.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Favorite {
    private Long id;
    private Long userId;
    private Long postId;
    private LocalDateTime favoritedAt;
    private boolean deleted;

    public static Favorite create(Long userId, Long postId, LocalDateTime now) {
        return Favorite.builder().userId(userId).postId(postId).favoritedAt(now).deleted(false).build();
    }

    public void cancel() { deleted = true; }
    public void restore(LocalDateTime now) { deleted = false; favoritedAt = now; }
}
""")

w("domain/model/FavoriteFactory.java", """
package com.novaplay.module.social.domain.model;

import java.time.LocalDateTime;

public final class FavoriteFactory {
    private FavoriteFactory() {}
    public static Favorite create(Long userId, Long postId, LocalDateTime now) {
        return Favorite.create(userId, postId, now);
    }
}
""")

# Follow
w("domain/model/Follow.java", """
package com.novaplay.module.social.domain.model;

import com.novaplay.module.social.domain.model.vo.FollowTarget;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Follow {
    private Long id;
    private Long followerId;
    private FollowTarget target;
    private boolean mutual;
    private LocalDateTime followedAt;
    private boolean deleted;

    public static Follow create(Long followerId, FollowTarget target, LocalDateTime now) {
        return Follow.builder().followerId(followerId).target(target).mutual(false)
                .followedAt(now).deleted(false).build();
    }

    public void unfollow() { deleted = true; mutual = false; }
    public void restore(LocalDateTime now) { deleted = false; followedAt = now; }
    public void markMutual(boolean mutual) { this.mutual = mutual; }
}
""")

w("domain/model/FollowFactory.java", """
package com.novaplay.module.social.domain.model;

import com.novaplay.module.social.domain.model.vo.FollowTarget;
import java.time.LocalDateTime;

public final class FollowFactory {
    private FollowFactory() {}
    public static Follow create(Long followerId, String followType, Long targetId, LocalDateTime now) {
        return Follow.create(followerId, FollowTarget.of(followType, targetId), now);
    }
}
""")

# Topic
w("domain/model/Topic.java", """
package com.novaplay.module.social.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.social.domain.enums.SocialErrorCode;
import com.novaplay.module.social.domain.enums.TopicStatus;
import com.novaplay.module.social.domain.model.vo.SortOrder;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Topic {
    private Long id;
    private String topicCode;
    private String name;
    private String description;
    private String coverUrl;
    private TopicStatus status;
    private boolean hotFlag;
    private SortOrder sortOrder;
    private long postCount;
    private long heatScore;
    private boolean deleted;

    public static Topic create(String code, String name, String description, String coverUrl, SortOrder sortOrder) {
        return Topic.builder().topicCode(code).name(name).description(description).coverUrl(coverUrl)
                .status(TopicStatus.ONLINE).hotFlag(false).sortOrder(sortOrder == null ? SortOrder.of(0) : sortOrder)
                .postCount(0).heatScore(0).deleted(false).build();
    }

    public void update(String name, String description, String coverUrl, SortOrder sortOrder) {
        if (name != null) this.name = name;
        if (description != null) this.description = description;
        if (coverUrl != null) this.coverUrl = coverUrl;
        if (sortOrder != null) this.sortOrder = sortOrder;
    }

    public void online() {
        if (status == TopicStatus.ONLINE) throw new BusinessException(SocialErrorCode.INVALID_TOPIC_STATUS);
        status = TopicStatus.ONLINE;
    }

    public void offline() {
        if (status == TopicStatus.OFFLINE) throw new BusinessException(SocialErrorCode.INVALID_TOPIC_STATUS);
        status = TopicStatus.OFFLINE;
    }

    public void markHot(boolean hot, SortOrder order) {
        this.hotFlag = hot;
        if (order != null) this.sortOrder = order;
    }

    public void increasePostCount() { postCount++; }
    public void decreasePostCount() { if (postCount > 0) postCount--; }
    public void adjustHeat(long delta) { heatScore = Math.max(0, heatScore + delta); }
}
""")

w("domain/model/TopicFactory.java", """
package com.novaplay.module.social.domain.model;

import com.novaplay.module.social.domain.model.vo.SortOrder;

public final class TopicFactory {
    private TopicFactory() {}
    public static Topic create(String code, String name, String description, String coverUrl, Integer sortOrder) {
        return Topic.create(code, name, description, coverUrl, SortOrder.of(sortOrder));
    }
}
""")

# Feed ReadModel
w("domain/model/FeedItem.java", """
package com.novaplay.module.social.domain.model;

import com.novaplay.module.social.domain.enums.FeedType;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
public class FeedItem {
    private Long id;
    private FeedType feedType;
    private Long ownerId;
    private Long postId;
    private Long authorId;
    private long score;
    private LocalDateTime publishedAt;
    private String extJson;
    private boolean deleted;

    public static FeedItem of(FeedType feedType, Long ownerId, Long postId, Long authorId, long score, LocalDateTime publishedAt) {
        return FeedItem.builder().feedType(feedType).ownerId(ownerId).postId(postId).authorId(authorId)
                .score(score).publishedAt(publishedAt).deleted(false).build();
    }

    public void markDeleted() { deleted = true; }
    public void updateScore(long score) { this.score = score; }
}
""")

w("domain/model/SocialOutboxEvent.java", """
package com.novaplay.module.social.domain.model;

import com.novaplay.module.social.domain.enums.OutboxStatus;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
public class SocialOutboxEvent {
    private Long id;
    private String eventId;
    private String eventType;
    private String routingKey;
    private String payloadJson;
    private OutboxStatus status;
    private int retryCount;
    private LocalDateTime nextRetryAt;
    private LocalDateTime sentAt;
    private String lastError;

    public void markSent(LocalDateTime now) {
        status = OutboxStatus.SENT;
        sentAt = now;
        lastError = null;
    }

    public void markFailed(String message, LocalDateTime nextRetry) {
        status = OutboxStatus.FAILED;
        retryCount++;
        lastError = message;
        nextRetryAt = nextRetry;
    }

    public void resetPending(LocalDateTime nextRetry) {
        status = OutboxStatus.PENDING;
        nextRetryAt = nextRetry;
    }
}
""")

# Specifications
for name, body in [
    ("PostSpecification", """
    public static boolean canEnterFeed(Post post) {
        return post != null && post.isPublishedPublic();
    }
    public static boolean isOwner(Post post, Long userId) {
        return post != null && userId != null && userId.equals(post.getAuthorId());
    }
"""),
    ("CommentSpecification", """
    public static boolean isActive(Comment comment) {
        return comment != null && !comment.isDeleted()
                && comment.getStatus() == com.novaplay.module.social.domain.enums.CommentStatus.NORMAL;
    }
"""),
    ("LikeSpecification", """
    public static boolean isActive(Like like) {
        return like != null && like.isActive() && !like.isDeleted();
    }
"""),
    ("FollowSpecification", """
    public static boolean isActive(Follow follow) {
        return follow != null && !follow.isDeleted();
    }
"""),
    ("TopicSpecification", """
    public static boolean isOnline(Topic topic) {
        return topic != null && !topic.isDeleted()
                && topic.getStatus() == com.novaplay.module.social.domain.enums.TopicStatus.ONLINE;
    }
"""),
]:
    w(f"domain/service/{name}.java", f"""
package com.novaplay.module.social.domain.service;

import com.novaplay.module.social.domain.model.*;

public final class {name} {{
    private {name}() {{}}
{body}
}}
""")

# Domain services
for agg, not_found in [
    ("Post", "POST_NOT_FOUND"),
    ("Comment", "COMMENT_NOT_FOUND"),
    ("Like", "LIKE_NOT_FOUND"),
    ("Favorite", "FAVORITE_NOT_FOUND"),
    ("Follow", "FOLLOW_NOT_FOUND"),
    ("Topic", "TOPIC_NOT_FOUND"),
]:
    w(f"domain/service/{agg}DomainService.java", f"""
package com.novaplay.module.social.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.social.domain.enums.SocialErrorCode;
import com.novaplay.module.social.domain.model.{agg};
import com.novaplay.module.social.domain.repository.{agg}Repository;
import java.util.Optional;

public class {agg}DomainService {{
    private final {agg}Repository repository;

    public {agg}DomainService({agg}Repository repository) {{
        this.repository = repository;
    }}

    public {agg} require(Long id) {{
        return repository.findById(id).orElseThrow(() -> new BusinessException(SocialErrorCode.{not_found}));
    }}

    public Optional<{agg}> find(Long id) {{
        return repository.findById(id);
    }}
}}
""")

# Domain events
for name, agg, fields in [
    ("PostCreatedDomainEvent", "Post", "Long postId, Long authorId"),
    ("PostUpdatedDomainEvent", "Post", "Long postId"),
    ("PostDeletedDomainEvent", "Post", "Long postId, Long authorId"),
    ("PostPublishedDomainEvent", "Post", "Long postId, Long authorId"),
    ("CommentCreatedDomainEvent", "Comment", "Long commentId, Long postId, Long userId"),
    ("CommentDeletedDomainEvent", "Comment", "Long commentId, Long postId"),
    ("LikeChangedDomainEvent", "Like", "String targetType, Long targetId, Long userId, boolean liked, long likeCount"),
    ("FavoriteChangedDomainEvent", "Favorite", "Long userId, Long postId, boolean favorited"),
    ("FollowChangedDomainEvent", "Follow", "Long followerId, String followType, Long followTargetId, boolean followed, boolean mutual"),
    ("TopicChangedDomainEvent", "Topic", "Long topicId, String status, boolean hotFlag"),
    ("FeedChangedDomainEvent", "Feed", "String feedType, Long ownerId"),
]:
    field_decls = ";\n    ".join(f"private final {f}" for f in fields.split(", "))
    ctor_params = fields
    assigns = "\n        ".join(f"this.{f.split()[-1]} = {f.split()[-1]};" for f in fields.split(", "))
    id_expr = fields.split(", ")[0].split()[-1]
    w(f"domain/event/{name}.java", f"""
package com.novaplay.module.social.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class {name} extends AbstractDomainEvent {{
    {field_decls};

    public {name}({ctor_params}) {{
        {assigns}
    }}

    @Override public String getAggregateId() {{ return String.valueOf({id_expr}); }}
    @Override public String getAggregateType() {{ return "{agg}"; }}
}}
""")

# Repositories
repos = {
    "PostRepository": """
    Optional<Post> findById(Long id);
    List<Post> findByAuthor(Long authorId, String status, int offset, int limit);
    long countByAuthor(Long authorId, String status);
    List<Post> findPublished(Long topicId, String visibility, int offset, int limit);
    long countPublished(Long topicId, String visibility);
    Post save(Post post);
    void update(Post post);
""",
    "CommentRepository": """
    Optional<Comment> findById(Long id);
    List<Comment> findByPost(Long postId, int offset, int limit);
    long countByPost(Long postId);
    Comment save(Comment comment);
    void update(Comment comment);
""",
    "LikeRepository": """
    Optional<Like> findById(Long id);
    Optional<Like> findByUserAndTarget(Long userId, String targetType, Long targetId);
    boolean existsActive(Long userId, String targetType, Long targetId);
    Like save(Like like);
    void update(Like like);
    long countByTarget(String targetType, Long targetId);
""",
    "FavoriteRepository": """
    Optional<Favorite> findById(Long id);
    Optional<Favorite> findByUserAndPost(Long userId, Long postId);
    boolean exists(Long userId, Long postId);
    List<Favorite> findByUser(Long userId, int offset, int limit);
    long countByUser(Long userId);
    Favorite save(Favorite favorite);
    void update(Favorite favorite);
""",
    "FollowRepository": """
    Optional<Follow> findById(Long id);
    Optional<Follow> findPair(Long followerId, String followType, Long targetId);
    boolean exists(Long followerId, String followType, Long targetId);
    List<Follow> findFollowers(String followType, Long targetId, int offset, int limit);
    long countFollowers(String followType, Long targetId);
    List<Follow> findFollowing(Long followerId, String followType, int offset, int limit);
    long countFollowing(Long followerId, String followType);
    Follow save(Follow follow);
    void update(Follow follow);
""",
    "TopicRepository": """
    Optional<Topic> findById(Long id);
    Optional<Topic> findByCode(String topicCode);
    boolean existsByCode(String topicCode);
    List<Topic> findHot(int limit);
    List<Topic> findByStatus(String status, int offset, int limit);
    long countByStatus(String status);
    Topic save(Topic topic);
    void update(Topic topic);
""",
    "FeedProjectionRepository": """
    Optional<FeedItem> findByKey(String feedType, Long ownerId, Long postId);
    List<FeedItem> findFeed(String feedType, Long ownerId, Long cursorScore, int limit);
    FeedItem upsert(FeedItem item);
    void deleteByKey(String feedType, Long ownerId, Long postId);
    void deleteByPost(Long postId);
""",
    "OutboxRepository": """
    SocialOutboxEvent save(SocialOutboxEvent event);
    void update(SocialOutboxEvent event);
    List<SocialOutboxEvent> findPending(LocalDateTime before, int limit);
""",
    "TopicRelationRepository": """
    void replaceRelations(Long postId, List<Long> topicIds);
    List<Long> findTopicIdsByPost(Long postId);
    List<Long> findPostIdsByTopic(Long topicId, int offset, int limit);
    long countPostsByTopic(Long topicId);
""",
}

for name, methods in repos.items():
    imports = "import com.novaplay.module.social.domain.model.*;\nimport java.util.*;\n"
    if "LocalDateTime" in methods:
        imports += "import java.time.LocalDateTime;\n"
    w(f"domain/repository/{name}.java", f"""
package com.novaplay.module.social.domain.repository;

{imports}
public interface {name} {{
{methods}
}}
""")

# Gateways
w("domain/gateway/SocialCacheGateway.java", """
package com.novaplay.module.social.domain.gateway;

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
}
""")

w("domain/gateway/GovernanceReportGateway.java", """
package com.novaplay.module.social.domain.gateway;

import java.util.List;

/**
 * Cross-context gateway to Governance report capability.
 * Social must not persist social_report; target_type=POST/COMMENT.
 */
public interface GovernanceReportGateway {
    Long report(String targetType, Long targetId, Long reporterId, String reportType, List<Long> evidenceOssFileIds);
}
""")

print("Domain layer done")
