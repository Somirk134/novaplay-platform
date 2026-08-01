package com.novaplay.module.user.application.service;

import com.novaplay.common.cache.CacheService;
import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.user.application.support.UserBriefResolver;
import com.novaplay.module.user.application.support.UserCacheKeys;
import com.novaplay.module.user.application.support.UserFinder;
import com.novaplay.module.user.domain.enums.UserErrorCode;
import com.novaplay.module.user.domain.enums.UserStatus;
import com.novaplay.module.user.domain.event.UserFollowedEvent;
import com.novaplay.module.user.domain.event.UserUnfollowedEvent;
import com.novaplay.module.user.domain.gateway.FollowRelationGateway;
import com.novaplay.module.user.domain.model.User;
import com.novaplay.module.user.domain.model.UserPreference;
import com.novaplay.module.user.domain.service.FollowDomainService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Follow use cases: the guard chain delegation, relation writes, the
 * mutual flag on the published event and homepage cache eviction.
 */
@ExtendWith(MockitoExtension.class)
class FollowApplicationServiceTest {

    @Mock
    private FollowRelationGateway followRelationGateway;
    @Mock
    private FollowDomainService followDomainService;
    @Mock
    private UserFinder userFinder;
    @Mock
    private UserBriefResolver userBriefResolver;
    @Mock
    private CacheService cacheService;
    @Mock
    private DomainEventPublisher eventPublisher;

    private final Clock clock = Clock.fixed(Instant.parse("2026-07-01T12:00:00Z"), ZoneOffset.UTC);

    private FollowApplicationService service;

    @BeforeEach
    void setUp() {
        service = new FollowApplicationService(followRelationGateway, followDomainService,
                userFinder, userBriefResolver, cacheService, eventPublisher, clock);
    }

    private User user(Long id) {
        return User.builder().id(id).status(UserStatus.NORMAL).build();
    }

    @Test
    @DisplayName("follow writes the relation, publishes the mutual-aware event and evicts homepages")
    void follow_success() {
        when(userFinder.loadUser(1L)).thenReturn(user(1L));
        when(userFinder.loadUser(2L)).thenReturn(user(2L));
        when(userFinder.loadOrInitPreference(2L)).thenReturn(UserPreference.defaultsFor(2L));
        when(followRelationGateway.isFollowing(2L, 1L)).thenReturn(true);

        service.follow(1L, 2L);

        verify(followDomainService).assertCanFollow(any(User.class), any(User.class), any());
        verify(followRelationGateway).follow(1L, 2L, clock.millis());
        ArgumentCaptor<UserFollowedEvent> captor = ArgumentCaptor.forClass(UserFollowedEvent.class);
        verify(eventPublisher).publish(captor.capture());
        assertThat(captor.getValue().isMutual()).isTrue();
        verify(cacheService).delete(UserCacheKeys.homepage(1L));
        verify(cacheService).delete(UserCacheKeys.homepage(2L));
    }

    @Test
    @DisplayName("unfollow on a missing relation throws NOT_FOLLOWED")
    void unfollow_notFollowed() {
        when(followRelationGateway.isFollowing(1L, 2L)).thenReturn(false);
        BusinessException ex = assertThrows(BusinessException.class, () -> service.unfollow(1L, 2L));
        assertThat(ex.getCode()).isEqualTo(UserErrorCode.NOT_FOLLOWED.getCode());
        verify(followRelationGateway, never()).unfollow(1L, 2L);
    }

    @Test
    @DisplayName("unfollow removes the relation and publishes the event")
    void unfollow_success() {
        when(followRelationGateway.isFollowing(1L, 2L)).thenReturn(true);

        service.unfollow(1L, 2L);

        verify(followRelationGateway).unfollow(1L, 2L);
        verify(eventPublisher).publish(any(UserUnfollowedEvent.class));
        verify(cacheService).delete(UserCacheKeys.homepage(1L));
        verify(cacheService).delete(UserCacheKeys.homepage(2L));
    }

    @Test
    @DisplayName("isMutual delegates to the domain service")
    void isMutual_delegates() {
        when(followDomainService.isMutual(1L, 2L)).thenReturn(true);
        assertThat(service.isMutual(1L, 2L)).isTrue();
        verify(followDomainService).isMutual(eq(1L), eq(2L));
    }
}
