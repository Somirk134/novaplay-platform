package com.novaplay.module.social.application.support;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SocialCacheKeysTest {
    @Test void keys() {
        assertEquals("social:post:1", SocialCacheKeys.post(1L));
        assertEquals("social:comment:1", SocialCacheKeys.comment(1L));
        assertEquals("social:feed:HOT:0", SocialCacheKeys.feed("HOT", 0L));
        assertEquals("social:favorite:1", SocialCacheKeys.favorite(1L));
        assertEquals("social:follow:USER:2", SocialCacheKeys.follow("USER", 2L));
        assertEquals("social:topic:3", SocialCacheKeys.topic(3L));
        assertEquals("social:topic:hot", SocialCacheKeys.topicHot());
        assertEquals("social:statistics:user:1", SocialCacheKeys.statistics("user", "1"));
        assertEquals("social:mq:idempotent:e", SocialCacheKeys.mqIdempotent("e"));
        assertNotNull(SocialCacheKeys.POST_TTL);
    }
}
