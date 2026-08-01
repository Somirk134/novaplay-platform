package com.novaplay.module.social.application.support;

import java.time.Duration;

public final class SocialCacheKeys {
    private SocialCacheKeys() {}
    public static final Duration POST_TTL = Duration.ofMinutes(15);
    public static final Duration COMMENT_TTL = Duration.ofMinutes(10);
    public static final Duration FEED_TTL = Duration.ofMinutes(5);
    public static final Duration FAVORITE_TTL = Duration.ofMinutes(15);
    public static final Duration FOLLOW_TTL = Duration.ofMinutes(30);
    public static final Duration TOPIC_TTL = Duration.ofMinutes(10);
    public static final Duration STATISTICS_TTL = Duration.ofMinutes(10);
    public static final Duration MQ_IDEMPOTENT_TTL = Duration.ofHours(24);

    public static String post(Long postId) { return "social:post:" + postId; }
    public static String comment(Long postId) { return "social:comment:" + postId; }
    public static String feed(String feedType, Long ownerId) { return "social:feed:" + feedType + ":" + ownerId; }
    public static String favorite(Long userId) { return "social:favorite:" + userId; }
    public static String follow(String followType, Long targetId) { return "social:follow:" + followType + ":" + targetId; }
    public static String topic(Long topicId) { return "social:topic:" + topicId; }
    public static String topicHot() { return "social:topic:hot"; }
    public static String statistics(String dim, String id) { return "social:statistics:" + dim + ":" + id; }
    public static String mqIdempotent(String eventId) { return "social:mq:idempotent:" + eventId; }
}
