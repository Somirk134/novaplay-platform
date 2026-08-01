package com.novaplay.module.social.infrastructure.cache;

import com.novaplay.common.cache.CacheService;
import com.novaplay.module.social.application.support.SocialCacheKeys;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SocialCacheGatewayImplTest {

    @Mock private CacheService cacheService;
    @InjectMocks private SocialCacheGatewayImpl gateway;

    @Test void evictOperations() {
        gateway.evictPost(1L);
        verify(cacheService).delete(SocialCacheKeys.post(1L));
        gateway.evictComment(2L);
        verify(cacheService).delete(SocialCacheKeys.comment(2L));
        gateway.evictFeed("HOT", 0L);
        verify(cacheService).delete(SocialCacheKeys.feed("HOT", 0L));
        gateway.evictFavorite(3L);
        verify(cacheService).delete(SocialCacheKeys.favorite(3L));
        gateway.evictFollow("USER", 4L);
        verify(cacheService).delete(SocialCacheKeys.follow("USER", 4L));
        gateway.evictTopic(5L);
        verify(cacheService).delete(SocialCacheKeys.topic(5L));
        gateway.evictTopicHot();
        verify(cacheService).delete(SocialCacheKeys.topicHot());
        gateway.evictStatistics("user", "1");
        verify(cacheService).delete(SocialCacheKeys.statistics("user", "1"));
        gateway.evictPost(null);
        gateway.evictComment(null);
    }

    @Test void mqIdempotency() {
        when(cacheService.exists("social:mq:idempotent:e1")).thenReturn(true);
        assertFalse(gateway.tryMarkMqProcessed("e1"));
        when(cacheService.exists("social:mq:idempotent:e2")).thenReturn(false);
        assertTrue(gateway.tryMarkMqProcessed("e2"));
        verify(cacheService).set("social:mq:idempotent:e2", "1", SocialCacheKeys.MQ_IDEMPOTENT_TTL);
    }
}
