#!/usr/bin/env python3
"""Generate Social Domain API (Published Language)."""
from pathlib import Path

API = Path(r"E:\code\NovaPlay\novaplay-services\novaplay-modules\novaplay-module-social\novaplay-module-social-api\src\main\java\com\novaplay\module\social")

def w(rel, content):
    p = API / rel
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(content.strip() + "\n", encoding="utf-8")
    print(rel)

SERIAL = """
import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
"""

def dto(name, fields, imports_extra=""):
    body = "\n".join(f"    private {t} {n};" for t, n in fields)
    return f"""package com.novaplay.module.social.api.dto;
{SERIAL}{imports_extra}
@Data
public class {name} implements Serializable {{
    @Serial private static final long serialVersionUID = 1L;
{body}
}}
"""

# Event topics
w("api/event/SocialEventTopics.java", """
package com.novaplay.module.social.api.event;

/**
 * Social domain outbound routing keys (frozen per docs/002 §22.5.2 / §22.6.4).
 */
public final class SocialEventTopics {
    private SocialEventTopics() {}
    public static final String POST_CREATED = "social.post.created";
    public static final String POST_UPDATED = "social.post.updated";
    public static final String POST_DELETED = "social.post.deleted";
    public static final String POST_PUBLISHED = "social.post.published";
    public static final String COMMENT_CREATED = "social.comment.created";
    public static final String COMMENT_DELETED = "social.comment.deleted";
    public static final String LIKE_CHANGED = "social.like.changed";
    public static final String FAVORITE_CHANGED = "social.favorite.changed";
    public static final String FOLLOW_CHANGED = "social.follow.changed";
    public static final String TOPIC_CHANGED = "social.topic.changed";
    public static final String FEED_CHANGED = "social.feed.changed";
}
""")

# Event DTOs
for name, fields in [
    ("PostCreatedEvent", [("String","eventId"),("Long","postId"),("Long","authorId"),("String","status"),("java.time.LocalDateTime","timestamp")]),
    ("PostUpdatedEvent", [("String","eventId"),("Long","postId"),("String","changeType"),("java.time.LocalDateTime","timestamp")]),
    ("PostDeletedEvent", [("String","eventId"),("Long","postId"),("Long","authorId"),("java.time.LocalDateTime","timestamp")]),
    ("PostPublishedEvent", [("String","eventId"),("Long","postId"),("Long","authorId"),("java.time.LocalDateTime","publishedAt"),("java.time.LocalDateTime","timestamp")]),
    ("CommentCreatedEvent", [("String","eventId"),("Long","commentId"),("Long","postId"),("Long","userId"),("java.time.LocalDateTime","timestamp")]),
    ("CommentDeletedEvent", [("String","eventId"),("Long","commentId"),("Long","postId"),("java.time.LocalDateTime","timestamp")]),
    ("LikeChangedEvent", [("String","eventId"),("String","targetType"),("Long","targetId"),("Long","userId"),("Boolean","liked"),("Long","likeCount"),("java.time.LocalDateTime","timestamp")]),
    ("FavoriteChangedEvent", [("String","eventId"),("Long","userId"),("Long","postId"),("Boolean","favorited"),("java.time.LocalDateTime","timestamp")]),
    ("FollowChangedEvent", [("String","eventId"),("Long","followerId"),("String","followType"),("Long","followTargetId"),("Boolean","followed"),("Boolean","isMutual"),("java.time.LocalDateTime","timestamp")]),
    ("TopicChangedEvent", [("String","eventId"),("Long","topicId"),("String","status"),("Boolean","hotFlag"),("java.time.LocalDateTime","timestamp")]),
    ("FeedChangedEvent", [("String","eventId"),("String","feedType"),("Long","ownerId"),("java.time.LocalDateTime","timestamp")]),
]:
    w(f"api/event/{name}.java", f"""
package com.novaplay.module.social.api.event;
{SERIAL}
@Data
public class {name} implements Serializable {{
    @Serial private static final long serialVersionUID = 1L;
""" + "\n".join(f"    private {t} {n};" for t,n in fields) + "\n}\n")

# Commands
commands = {
    "CreatePostCommand": [("Long","authorId"),("String","content"),("java.util.List<PostMediaDTO>","media"),("String","visibility"),("Long","gameId"),("Long","companionId"),("Long","studioId"),("java.util.List<Long>","topicIds"),("Boolean","submitAudit")],
    "UpdatePostCommand": [("Long","postId"),("Long","operatorId"),("String","content"),("java.util.List<PostMediaDTO>","media"),("String","visibility"),("Long","gameId"),("Long","companionId"),("Long","studioId"),("java.util.List<Long>","topicIds")],
    "PublishPostCommand": [("Long","postId"),("Long","operatorId")],
    "DeletePostCommand": [("Long","postId"),("Long","operatorId"),("String","reason")],
    "HidePostCommand": [("Long","postId"),("Long","operatorId"),("String","reason")],
    "CreateCommentCommand": [("Long","postId"),("Long","userId"),("String","content"),("Long","parentId"),("Long","replyToUserId")],
    "DeleteCommentCommand": [("Long","commentId"),("Long","operatorId")],
    "LikeCommand": [("Long","userId"),("String","targetType"),("Long","targetId")],
    "UnlikeCommand": [("Long","userId"),("String","targetType"),("Long","targetId")],
    "FavoritePostCommand": [("Long","userId"),("Long","postId")],
    "UnfavoritePostCommand": [("Long","userId"),("Long","postId")],
    "FollowCommand": [("Long","followerId"),("String","followType"),("Long","followTargetId")],
    "UnfollowCommand": [("Long","followerId"),("String","followType"),("Long","followTargetId")],
    "CreateTopicCommand": [("String","topicCode"),("String","name"),("String","description"),("String","coverUrl"),("Integer","sortOrder")],
    "UpdateTopicCommand": [("Long","topicId"),("String","name"),("String","description"),("String","coverUrl"),("Integer","sortOrder")],
    "OnlineTopicCommand": [("Long","topicId")],
    "OfflineTopicCommand": [("Long","topicId")],
    "MarkTopicHotCommand": [("Long","topicId"),("Boolean","hotFlag"),("Integer","sortOrder")],
    "EnableTopicCommand": [("Long","topicId")],
    "DisableTopicCommand": [("Long","topicId")],
    "ReportPostCommand": [("Long","reporterId"),("Long","postId"),("String","reportType"),("java.util.List<Long>","evidenceOssFileIds")],
    "ReportCommentCommand": [("Long","reporterId"),("Long","commentId"),("String","reportType"),("java.util.List<Long>","evidenceOssFileIds")],
}
for name, fields in commands.items():
    w(f"api/dto/{name}.java", dto(name, fields))

# Queries
queries = {
    "GetPostQuery": [("Long","postId"),("Long","viewerId")],
    "ListPostsQuery": [("Long","authorId"),("Long","topicId"),("String","status"),("String","visibility"),("Integer","page"),("Integer","size"),("String","sort")],
    "ListCommentsQuery": [("Long","postId"),("Integer","page"),("Integer","size")],
    "GetFeedQuery": [("String","feedType"),("Long","ownerId"),("String","cursor"),("Integer","size")],
    "ListFavoritesQuery": [("Long","userId"),("Integer","page"),("Integer","size")],
    "ListFollowersQuery": [("String","followType"),("Long","targetId"),("Integer","page"),("Integer","size")],
    "ListFollowingQuery": [("Long","followerId"),("String","followType"),("Integer","page"),("Integer","size")],
    "IsFollowingQuery": [("Long","followerId"),("String","followType"),("Long","targetId")],
    "GetTopicQuery": [("Long","topicId"),("String","topicCode")],
    "ListHotTopicsQuery": [("Integer","limit")],
    "ListTopicsQuery": [("String","status"),("Integer","page"),("Integer","size")],
    "HasLikedQuery": [("Long","userId"),("String","targetType"),("Long","targetId")],
    "GetPostStatisticsQuery": [("Long","postId")],
    "GetUserSocialStatisticsQuery": [("Long","userId")],
    "GetTopicStatisticsQuery": [("Long","topicId")],
    "GetFollowStatisticsQuery": [("String","followType"),("Long","targetId")],
    "TopicPostsQuery": [("Long","topicId"),("Integer","page"),("Integer","size")],
}
for name, fields in queries.items():
    w(f"api/dto/{name}.java", dto(name, fields))

# Response DTOs
responses = {
    "PostMediaDTO": [("Long","mediaId"),("String","mediaType"),("Long","ossFileId"),("String","mediaUrl"),("String","coverUrl"),("Integer","width"),("Integer","height"),("Integer","durationMs"),("Integer","sortOrder")],
    "PostDTO": [("Long","postId"),("Long","authorId"),("String","content"),("String","status"),("String","visibility"),("String","auditStatus"),("java.util.List<PostMediaDTO>","media"),("java.util.List<Long>","topicIds"),("Long","gameId"),("Long","companionId"),("Long","studioId"),("Long","likeCount"),("Long","commentCount"),("Long","favoriteCount"),("Long","shareCount"),("Long","viewCount"),("String","coverUrl"),("java.time.LocalDateTime","publishedAt"),("java.time.LocalDateTime","createdAt")],
    "PostSummaryDTO": [("Long","postId"),("Long","authorId"),("String","content"),("String","status"),("String","visibility"),("String","coverUrl"),("Long","likeCount"),("Long","commentCount"),("Long","favoriteCount"),("java.time.LocalDateTime","publishedAt")],
    "CommentDTO": [("Long","commentId"),("Long","postId"),("Long","userId"),("String","content"),("Long","parentId"),("Long","rootId"),("Long","replyToUserId"),("Long","replyCount"),("Long","likeCount"),("String","status"),("java.time.LocalDateTime","createdAt")],
    "FeedItemDTO": [("String","feedType"),("Long","ownerId"),("Long","postId"),("Long","authorId"),("Long","score"),("java.time.LocalDateTime","publishedAt")],
    "CursorPageDTO": [("java.util.List<FeedItemDTO>","items"),("String","nextCursor"),("Boolean","hasMore")],
    "FollowUserDTO": [("Long","followerId"),("String","followType"),("Long","followTargetId"),("Boolean","isMutual"),("java.time.LocalDateTime","followedAt")],
    "FollowTargetDTO": [("Long","followerId"),("String","followType"),("Long","followTargetId"),("Boolean","isMutual"),("java.time.LocalDateTime","followedAt")],
    "FollowDTO": [("Long","followerId"),("String","followType"),("Long","followTargetId"),("Boolean","isMutual"),("java.time.LocalDateTime","createdAt")],
    "TopicDTO": [("Long","topicId"),("String","topicCode"),("String","name"),("String","description"),("String","coverUrl"),("String","status"),("Boolean","hotFlag"),("Integer","sortOrder"),("Long","postCount"),("Long","heatScore")],
    "PostStatisticsDTO": [("Long","postId"),("Long","likeCount"),("Long","commentCount"),("Long","favoriteCount"),("Long","shareCount"),("Long","viewCount")],
    "UserSocialStatisticsDTO": [("Long","userId"),("Long","followingCount"),("Long","followersCount"),("Long","postCount")],
    "TopicStatisticsDTO": [("Long","topicId"),("Long","postCount"),("Long","heatScore")],
    "FollowStatisticsDTO": [("String","followType"),("Long","targetId"),("Long","followerCount"),("Long","followingCount")],
    "SocialAdminStatisticsDTO": [("Long","postCount"),("Long","commentCount"),("Long","likeCount"),("Long","followCount"),("Long","topicCount"),("Long","publishedPostCount")],
}
for name, fields in responses.items():
    w(f"api/dto/{name}.java", dto(name, fields))

# APIs
w("api/SocialApi.java", """
package com.novaplay.module.social.api;

import com.novaplay.module.social.api.dto.*;

public interface SocialApi {
    Long createPost(CreatePostCommand command);
    void updatePost(UpdatePostCommand command);
    void publishPost(PublishPostCommand command);
    void deletePost(DeletePostCommand command);
    void hidePost(HidePostCommand command);
    Long createComment(CreateCommentCommand command);
    void deleteComment(DeleteCommentCommand command);
    void like(LikeCommand command);
    void unlike(UnlikeCommand command);
    void favorite(FavoritePostCommand command);
    void cancelFavorite(UnfavoritePostCommand command);
    void follow(FollowCommand command);
    void unfollow(UnfollowCommand command);
    Long createTopic(CreateTopicCommand command);
    void updateTopic(UpdateTopicCommand command);
    void enableTopic(EnableTopicCommand command);
    void disableTopic(DisableTopicCommand command);
    void onlineTopic(OnlineTopicCommand command);
    void offlineTopic(OfflineTopicCommand command);
    void markTopicHot(MarkTopicHotCommand command);
    Long reportPost(ReportPostCommand command);
    Long reportComment(ReportCommentCommand command);
}
""")

w("api/SocialQueryApi.java", """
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
""")

w("api/SocialStatisticsApi.java", """
package com.novaplay.module.social.api;

import com.novaplay.module.social.api.dto.*;

public interface SocialStatisticsApi {
    PostStatisticsDTO getPostStatistics(GetPostStatisticsQuery query);
    UserSocialStatisticsDTO getUserSocialStatistics(GetUserSocialStatisticsQuery query);
    TopicStatisticsDTO getTopicStatistics(GetTopicStatisticsQuery query);
    FollowStatisticsDTO getFollowStatistics(GetFollowStatisticsQuery query);
    SocialAdminStatisticsDTO getAdminStatistics();
}
""")

w("api/package-info.java", "/** Social Domain Published Language. */\npackage com.novaplay.module.social.api;\n")
print("API done")
