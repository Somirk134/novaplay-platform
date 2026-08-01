package com.novaplay.module.user.application.service;

import com.novaplay.common.cache.CacheService;
import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.user.application.assembler.UserAssembler;
import com.novaplay.module.user.application.command.DeactivateCommand;
import com.novaplay.module.user.application.support.UserCacheKeys;
import com.novaplay.module.user.application.support.UserFinder;
import com.novaplay.module.user.domain.enums.DeactivateStatus;
import com.novaplay.module.user.domain.enums.UserErrorCode;
import com.novaplay.module.user.domain.enums.UserStatus;
import com.novaplay.module.user.domain.event.UserDeactivatedEvent;
import com.novaplay.module.user.domain.gateway.AccountGateway;
import com.novaplay.module.user.domain.model.DeactivateApply;
import com.novaplay.module.user.domain.model.User;
import com.novaplay.module.user.domain.repository.DeactivateApplyRepository;
import com.novaplay.module.user.domain.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Deactivation flow: apply opens the cooling window, duplicates are
 * refused, cancel aborts, confirm after cooling deactivates the user
 * and kicks the identity session.
 */
@ExtendWith(MockitoExtension.class)
class DeactivateApplicationServiceTest {

    @Mock
    private DeactivateApplyRepository deactivateApplyRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private UserFinder userFinder;
    @Mock
    private UserAssembler userAssembler;
    @Mock
    private AccountGateway accountGateway;
    @Mock
    private CacheService cacheService;
    @Mock
    private DomainEventPublisher eventPublisher;

    private final Clock clock = Clock.fixed(Instant.parse("2026-07-01T12:00:00Z"), ZoneOffset.UTC);

    private DeactivateApplicationService service;

    @BeforeEach
    void setUp() {
        service = new DeactivateApplicationService(deactivateApplyRepository, userRepository,
                userFinder, userAssembler, accountGateway, cacheService, eventPublisher, clock);
    }

    private User activeUser() {
        return User.builder().id(1L).accountId(11L).status(UserStatus.NORMAL).build();
    }

    @Test
    @DisplayName("apply opens a cooling window seven days out")
    void apply_opensCooling() {
        when(userFinder.loadUser(1L)).thenReturn(activeUser());
        when(deactivateApplyRepository.findOngoingByUserId(1L)).thenReturn(Optional.empty());
        when(deactivateApplyRepository.save(any(DeactivateApply.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.apply(1L, new DeactivateCommand("不想玩了"));

        ArgumentCaptor<DeactivateApply> captor = ArgumentCaptor.forClass(DeactivateApply.class);
        verify(deactivateApplyRepository).save(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(DeactivateStatus.COOLING);
        assertThat(captor.getValue().getCoolingEndAt())
                .isEqualTo(LocalDateTime.now(clock).plusDays(DeactivateApply.COOLING_DAYS));
    }

    @Test
    @DisplayName("a second apply while one is ongoing is refused")
    void apply_duplicateRefused() {
        when(userFinder.loadUser(1L)).thenReturn(activeUser());
        when(deactivateApplyRepository.findOngoingByUserId(1L)).thenReturn(Optional.of(
                DeactivateApply.submit(1L, null, LocalDateTime.now(clock))));
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.apply(1L, new DeactivateCommand(null)));
        assertThat(ex.getCode()).isEqualTo(UserErrorCode.DEACTIVATE_APPLY_EXISTS.getCode());
    }

    @Test
    @DisplayName("cancel aborts the ongoing apply")
    void cancel_aborts() {
        DeactivateApply apply = DeactivateApply.submit(1L, null, LocalDateTime.now(clock));
        when(deactivateApplyRepository.findOngoingByUserId(1L)).thenReturn(Optional.of(apply));

        service.cancel(1L);

        assertThat(apply.getStatus()).isEqualTo(DeactivateStatus.CANCELLED);
        verify(deactivateApplyRepository).update(apply);
    }

    @Test
    @DisplayName("cancel without an ongoing apply throws DEACTIVATE_APPLY_NOT_FOUND")
    void cancel_missing() {
        when(deactivateApplyRepository.findOngoingByUserId(1L)).thenReturn(Optional.empty());
        BusinessException ex = assertThrows(BusinessException.class, () -> service.cancel(1L));
        assertThat(ex.getCode()).isEqualTo(UserErrorCode.DEACTIVATE_APPLY_NOT_FOUND.getCode());
    }

    @Test
    @DisplayName("confirm after cooling deactivates, kicks the session and publishes the event")
    void confirm_afterCooling() {
        DeactivateApply apply = DeactivateApply.submit(
                1L, null, LocalDateTime.now(clock).minusDays(DeactivateApply.COOLING_DAYS + 1));
        when(deactivateApplyRepository.findOngoingByUserId(1L)).thenReturn(Optional.of(apply));
        User user = activeUser();
        when(userFinder.loadUser(1L)).thenReturn(user);

        service.confirm(1L);

        assertThat(apply.getStatus()).isEqualTo(DeactivateStatus.COMPLETED);
        assertThat(user.getStatus()).isEqualTo(UserStatus.DEACTIVATED);
        verify(userRepository).update(user);
        verify(accountGateway).kickout(11L);
        verify(eventPublisher).publish(any(UserDeactivatedEvent.class));
        verify(cacheService).delete(UserCacheKeys.profile(1L));
        verify(cacheService).delete(UserCacheKeys.homepage(1L));
    }

    @Test
    @DisplayName("confirm inside the cooling window is refused")
    void confirm_insideCooling() {
        DeactivateApply apply = DeactivateApply.submit(1L, null, LocalDateTime.now(clock));
        when(deactivateApplyRepository.findOngoingByUserId(1L)).thenReturn(Optional.of(apply));
        BusinessException ex = assertThrows(BusinessException.class, () -> service.confirm(1L));
        assertThat(ex.getCode()).isEqualTo(UserErrorCode.DEACTIVATE_COOLING_NOT_ENDED.getCode());
    }
}
