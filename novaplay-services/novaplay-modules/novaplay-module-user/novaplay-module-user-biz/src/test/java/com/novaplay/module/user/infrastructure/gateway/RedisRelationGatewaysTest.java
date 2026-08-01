package com.novaplay.module.user.infrastructure.gateway;

import com.novaplay.module.user.application.support.UserCacheKeys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;

import java.util.LinkedHashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Redis ZSet gateways: the mirrored following/followers writes, the
 * score-based membership checks and the newest-first paging contract.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class RedisRelationGatewaysTest {

    @Mock
    private StringRedisTemplate redisTemplate;
    @Mock
    private ZSetOperations<String, String> zSetOperations;

    @BeforeEach
    void setUp() {
        when(redisTemplate.opsForZSet()).thenReturn(zSetOperations);
    }

    @Nested
    @DisplayName("RedisFollowRelationGateway")
    class FollowGatewayTest {

        private RedisFollowRelationGateway gateway;

        @BeforeEach
        void init() {
            gateway = new RedisFollowRelationGateway(redisTemplate);
        }

        @Test
        @DisplayName("follow writes both mirrored ZSets with the same timestamp")
        void follow_writesBothSides() {
            gateway.follow(1L, 2L, 1000L);
            verify(zSetOperations).add(UserCacheKeys.following(1L), "2", 1000L);
            verify(zSetOperations).add(UserCacheKeys.followers(2L), "1", 1000L);
        }

        @Test
        @DisplayName("unfollow removes both mirrored members")
        void unfollow_removesBothSides() {
            gateway.unfollow(1L, 2L);
            verify(zSetOperations).remove(UserCacheKeys.following(1L), "2");
            verify(zSetOperations).remove(UserCacheKeys.followers(2L), "1");
        }

        @Test
        @DisplayName("isFollowing is true only when a score exists")
        void isFollowing_scoreBased() {
            when(zSetOperations.score(UserCacheKeys.following(1L), "2")).thenReturn(1000.0);
            assertThat(gateway.isFollowing(1L, 2L)).isTrue();
            when(zSetOperations.score(UserCacheKeys.following(1L), "2")).thenReturn(null);
            assertThat(gateway.isFollowing(1L, 2L)).isFalse();
        }

        @Test
        @DisplayName("counts treat a null zCard as zero")
        void counts_nullSafe() {
            when(zSetOperations.zCard(UserCacheKeys.following(1L))).thenReturn(null);
            when(zSetOperations.zCard(UserCacheKeys.followers(1L))).thenReturn(5L);
            assertThat(gateway.followingCount(1L)).isZero();
            assertThat(gateway.followerCount(1L)).isEqualTo(5L);
        }

        @Test
        @DisplayName("paging maps reverse-range members to ids")
        void page_mapsMembers() {
            Set<String> members = new LinkedHashSet<>(Set.of("3"));
            members.add("2");
            when(zSetOperations.reverseRange(UserCacheKeys.following(1L), 0, 1))
                    .thenReturn(members);
            assertThat(gateway.followingPage(1L, 0, 2)).containsExactly(3L, 2L);
        }

        @Test
        @DisplayName("a non-positive limit short-circuits without touching redis")
        void page_zeroLimit() {
            assertThat(gateway.followingPage(1L, 0, 0)).isEmpty();
            verify(zSetOperations, never()).reverseRange(UserCacheKeys.following(1L), 0, -1);
        }
    }

    @Nested
    @DisplayName("RedisBlacklistGateway")
    class BlacklistGatewayTest {

        private RedisBlacklistGateway gateway;

        @BeforeEach
        void init() {
            gateway = new RedisBlacklistGateway(redisTemplate);
        }

        @Test
        @DisplayName("block/unblock write the per-user blacklist ZSet")
        void blockUnblock() {
            gateway.block(1L, 2L, 1000L);
            verify(zSetOperations).add(UserCacheKeys.blacklist(1L), "2", 1000L);
            gateway.unblock(1L, 2L);
            verify(zSetOperations).remove(UserCacheKeys.blacklist(1L), "2");
        }

        @Test
        @DisplayName("isBlocked is true only when a score exists")
        void isBlocked_scoreBased() {
            when(zSetOperations.score(UserCacheKeys.blacklist(1L), "2")).thenReturn(1000.0);
            assertThat(gateway.isBlocked(1L, 2L)).isTrue();
            when(zSetOperations.score(UserCacheKeys.blacklist(1L), "2")).thenReturn(null);
            assertThat(gateway.isBlocked(1L, 2L)).isFalse();
        }

        @Test
        @DisplayName("count and page are null-safe")
        void countAndPage_nullSafe() {
            when(zSetOperations.zCard(UserCacheKeys.blacklist(1L))).thenReturn(null);
            when(zSetOperations.reverseRange(UserCacheKeys.blacklist(1L), 0, 9)).thenReturn(null);
            assertThat(gateway.count(1L)).isZero();
            assertThat(gateway.page(1L, 0, 10)).isEmpty();
        }
    }
}
