package com.novaplay.module.user.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.id.IdService;
import com.novaplay.module.user.domain.event.UserRegisteredEvent;
import com.novaplay.module.user.domain.model.User;
import com.novaplay.module.user.domain.model.UserPreference;
import com.novaplay.module.user.domain.model.UserProfile;
import com.novaplay.module.user.domain.model.vo.Nickname;
import com.novaplay.module.user.domain.repository.UserPreferenceRepository;
import com.novaplay.module.user.domain.repository.UserProfileRepository;
import com.novaplay.module.user.domain.repository.UserRepository;
import com.novaplay.module.user.domain.repository.UserSecuritySettingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Registration provisioning: idempotency, profile/preference bootstrap and invite code.
 */
@ExtendWith(MockitoExtension.class)
class UserRegistrationApplicationServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private UserProfileRepository userProfileRepository;
    @Mock
    private UserPreferenceRepository userPreferenceRepository;
    @Mock
    private UserSecuritySettingRepository securitySettingRepository;
    @Mock
    private IdService idService;
    @Mock
    private DomainEventPublisher eventPublisher;

    private UserRegistrationApplicationService service;

    @BeforeEach
    void setUp() {
        service = new UserRegistrationApplicationService(
                userRepository, userProfileRepository, userPreferenceRepository,
                securitySettingRepository, idService, eventPublisher);
    }

    @Test
    @DisplayName("registerFromAccount provisions user, profile, preference, invite code and event")
    void registerFromAccount_newUser() {
        when(userRepository.findByAccountId(100L)).thenReturn(Optional.empty());
        when(idService.nextIdStr()).thenReturn("1234567890123456789", "9876543210987654321");

        User saved = User.builder()
                .id(1L)
                .accountId(100L)
                .userNo("U1234567890123456789")
                .nickname(Nickname.of("Nova"))
                .inviteCode("9876543210987654")
                .build();
        when(userRepository.save(any(User.class))).thenReturn(saved);
        when(userProfileRepository.save(any(UserProfile.class)))
                .thenAnswer(inv -> inv.getArgument(0));
        when(userPreferenceRepository.save(any(UserPreference.class)))
                .thenAnswer(inv -> inv.getArgument(0));
        when(securitySettingRepository.save(any()))
                .thenAnswer(inv -> inv.getArgument(0));

        User result = service.registerFromAccount(100L, "Nova", 5L);

        assertThat(result.getId()).isEqualTo(1L);
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertThat(userCaptor.getValue().getInviteCode()).isEqualTo("6543210987654321");
        verify(userProfileRepository).save(any(UserProfile.class));
        verify(userPreferenceRepository).save(any(UserPreference.class));
        verify(securitySettingRepository).save(any());
        verify(eventPublisher).publish(any(UserRegisteredEvent.class));
    }

    @Test
    @DisplayName("registerFromAccount is idempotent when account already exists")
    void registerFromAccount_existingUser() {
        User existing = User.builder().id(9L).accountId(100L).build();
        when(userRepository.findByAccountId(100L)).thenReturn(Optional.of(existing));

        User result = service.registerFromAccount(100L, "Nova", null);

        assertThat(result).isSameAs(existing);
        verify(userRepository, never()).save(any());
        verify(eventPublisher, never()).publish(any());
    }
}
