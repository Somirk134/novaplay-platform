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
