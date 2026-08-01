package com.novaplay.module.user.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.user.domain.enums.UserErrorCode;
import com.novaplay.module.user.domain.enums.UserStatus;
import com.novaplay.module.user.domain.gateway.BlacklistGateway;
import com.novaplay.module.user.domain.gateway.FollowRelationGateway;
import com.novaplay.module.user.domain.model.User;
import com.novaplay.module.user.domain.model.vo.PrivacySettings;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

/**
 * Follow guard chain: self-follow, target liveness, target privacy,
 * blacklist, duplication - plus the mutual-follow check.
 */
@ExtendWith(MockitoExtension.class)
class FollowDomainServiceTest {

    @Mock
    private FollowRelationGateway followRelationGateway;
    @Mock
    private BlacklistGateway blacklistGateway;

    private FollowDomainService service;

    private final User follower = User.builder().id(1L).status(UserStatus.NORMAL).build();
    private final User target = User.builder().id(2L).status(UserStatus.NORMAL).build();

    @BeforeEach
    void setUp() {
        service = new FollowDomainService(followRelationGateway, blacklistGateway);
    }

    @Test
    @DisplayName("a clean pair passes the whole guard chain")
    void assertCanFollow_passes() {
        when(blacklistGateway.isBlocked(2L, 1L)).thenReturn(false);
        when(followRelationGateway.isFollowing(1L, 2L)).thenReturn(false);
        assertThatCode(() -> service.assertCanFollow(follower, target, PrivacySettings.defaults()))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("self-follow is rejected")
    void assertCanFollow_self() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.assertCanFollow(follower, follower, PrivacySettings.defaults()));
        assertThat(ex.getCode()).isEqualTo(UserErrorCode.CANNOT_FOLLOW_SELF.getCode());
    }

    @Test
    @DisplayName("a banned target cannot be followed")
    void assertCanFollow_bannedTarget() {
        User banned = User.builder().id(2L).status(UserStatus.BANNED).build();
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.assertCanFollow(follower, banned, PrivacySettings.defaults()));
        assertThat(ex.getCode()).isEqualTo(UserErrorCode.USER_BANNED.getCode());
    }

    @Test
    @DisplayName("a target refusing follows blocks the attempt")
    void assertCanFollow_privacyClosed() {
        PrivacySettings noFollow = new PrivacySettings(true, true, true, true, true, false, true);
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.assertCanFollow(follower, target, noFollow));
        assertThat(ex.getCode()).isEqualTo(UserErrorCode.FOLLOW_BLOCKED.getCode());
    }

    @Test
    @DisplayName("being on the target's blacklist blocks the attempt")
    void assertCanFollow_blocked() {
        when(blacklistGateway.isBlocked(2L, 1L)).thenReturn(true);
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.assertCanFollow(follower, target, PrivacySettings.defaults()));
        assertThat(ex.getCode()).isEqualTo(UserErrorCode.BLOCKED_BY_TARGET.getCode());
    }

    @Test
    @DisplayName("double-follow is rejected")
    void assertCanFollow_duplicate() {
        when(blacklistGateway.isBlocked(2L, 1L)).thenReturn(false);
        when(followRelationGateway.isFollowing(1L, 2L)).thenReturn(true);
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.assertCanFollow(follower, target, PrivacySettings.defaults()));
        assertThat(ex.getCode()).isEqualTo(UserErrorCode.ALREADY_FOLLOWED.getCode());
    }

    @Test
    @DisplayName("mutual requires both directions")
    void isMutual() {
        lenient().when(followRelationGateway.isFollowing(1L, 2L)).thenReturn(true);
        lenient().when(followRelationGateway.isFollowing(2L, 1L)).thenReturn(true);
        assertThat(service.isMutual(1L, 2L)).isTrue();

        lenient().when(followRelationGateway.isFollowing(2L, 1L)).thenReturn(false);
        assertThat(service.isMutual(1L, 2L)).isFalse();
    }
}
