package com.novaplay.module.user.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.user.application.assembler.UserAssembler;
import com.novaplay.module.user.application.command.AuditRealNameCommand;
import com.novaplay.module.user.application.command.RealNameApplyCommand;
import com.novaplay.module.user.application.support.UserFinder;
import com.novaplay.module.user.domain.enums.UserErrorCode;
import com.novaplay.module.user.domain.enums.UserStatus;
import com.novaplay.module.user.domain.event.CreditChangedEvent;
import com.novaplay.module.user.domain.event.RealNameAppliedEvent;
import com.novaplay.module.user.domain.event.RealNameApprovedEvent;
import com.novaplay.module.user.domain.event.RealNameRejectedEvent;
import com.novaplay.module.user.domain.model.RealNameApply;
import com.novaplay.module.user.domain.model.User;
import com.novaplay.module.user.domain.model.vo.CreditScore;
import com.novaplay.module.user.domain.model.vo.IdCardNo;
import com.novaplay.module.user.domain.model.vo.RealName;
import com.novaplay.module.user.domain.repository.RealNameApplyRepository;
import com.novaplay.module.user.domain.repository.UserRepository;
import com.novaplay.module.user.domain.service.CreditPolicy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Real-name flow: submit guards (already verified / pending apply /
 * bound id card), the approve transition with the +10 credit bonus and
 * the reject transition.
 */
@ExtendWith(MockitoExtension.class)
class RealNameApplicationServiceTest {

    private static final String VALID_ID = "11010519491231002X";

    @Mock
    private RealNameApplyRepository realNameApplyRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private UserFinder userFinder;
    @Mock
    private UserAssembler userAssembler;
    @Mock
    private DomainEventPublisher eventPublisher;

    private final CreditPolicy creditPolicy = new CreditPolicy();
    private final Clock clock = Clock.fixed(Instant.parse("2026-07-01T12:00:00Z"), ZoneOffset.UTC);

    private RealNameApplicationService service;

    @BeforeEach
    void setUp() {
        service = new RealNameApplicationService(realNameApplyRepository, userRepository,
                userFinder, userAssembler, creditPolicy, eventPublisher, clock);
    }

    private User user(boolean realNamed) {
        return User.builder().id(1L).status(UserStatus.NORMAL)
                .realNamed(realNamed).creditScore(CreditScore.initial()).build();
    }

    @Test
    @DisplayName("apply persists a PENDING apply and publishes the applied event")
    void apply_success() {
        when(userFinder.loadUser(1L)).thenReturn(user(false));
        when(realNameApplyRepository.findLatestByUserId(1L)).thenReturn(Optional.empty());
        when(realNameApplyRepository.existsApprovedByIdCard(any(IdCardNo.class))).thenReturn(false);
        when(realNameApplyRepository.save(any(RealNameApply.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.apply(1L, new RealNameApplyCommand("张三", VALID_ID));

        verify(realNameApplyRepository).save(any(RealNameApply.class));
        verify(eventPublisher).publish(any(RealNameAppliedEvent.class));
    }

    @Test
    @DisplayName("an already verified user cannot apply again")
    void apply_alreadyVerified() {
        when(userFinder.loadUser(1L)).thenReturn(user(true));
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.apply(1L, new RealNameApplyCommand("张三", VALID_ID)));
        assertThat(ex.getCode()).isEqualTo(UserErrorCode.REAL_NAME_ALREADY_VERIFIED.getCode());
    }

    @Test
    @DisplayName("a pending apply blocks re-submission")
    void apply_pendingExists() {
        when(userFinder.loadUser(1L)).thenReturn(user(false));
        when(realNameApplyRepository.findLatestByUserId(1L)).thenReturn(Optional.of(
                RealNameApply.submit(1L, RealName.of("张三"), IdCardNo.of(VALID_ID))));
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.apply(1L, new RealNameApplyCommand("张三", VALID_ID)));
        assertThat(ex.getCode()).isEqualTo(UserErrorCode.REAL_NAME_APPLY_PENDING.getCode());
    }

    @Test
    @DisplayName("an id card already bound to an approved apply is rejected")
    void apply_idCardBound() {
        when(userFinder.loadUser(1L)).thenReturn(user(false));
        when(realNameApplyRepository.findLatestByUserId(1L)).thenReturn(Optional.empty());
        when(realNameApplyRepository.existsApprovedByIdCard(any(IdCardNo.class))).thenReturn(true);
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.apply(1L, new RealNameApplyCommand("张三", VALID_ID)));
        assertThat(ex.getCode()).isEqualTo(UserErrorCode.ID_CARD_ALREADY_BOUND.getCode());
        verify(realNameApplyRepository, never()).save(any());
    }

    @Test
    @DisplayName("approval marks the user real-named, grants +10 credit and publishes both events")
    void audit_approve() {
        RealNameApply apply = RealNameApply.submit(1L, RealName.of("张三"), IdCardNo.of(VALID_ID));
        when(realNameApplyRepository.findById(9L)).thenReturn(Optional.of(apply));
        User user = user(false);
        when(userFinder.loadUser(1L)).thenReturn(user);

        service.audit(new AuditRealNameCommand(9L, true, null));

        assertThat(user.isRealNamed()).isTrue();
        assertThat(user.getCreditScore().value())
                .isEqualTo(CreditScore.INITIAL + CreditPolicy.REAL_NAME_BONUS);
        verify(realNameApplyRepository).update(apply);
        verify(userRepository).update(user);
        verify(eventPublisher).publish(any(RealNameApprovedEvent.class));
        verify(eventPublisher).publish(any(CreditChangedEvent.class));
    }

    @Test
    @DisplayName("rejection stores the reason and publishes the rejected event")
    void audit_reject() {
        RealNameApply apply = RealNameApply.submit(1L, RealName.of("张三"), IdCardNo.of(VALID_ID));
        when(realNameApplyRepository.findById(9L)).thenReturn(Optional.of(apply));

        service.audit(new AuditRealNameCommand(9L, false, "信息不一致"));

        assertThat(apply.getRejectReason()).isEqualTo("信息不一致");
        verify(realNameApplyRepository).update(apply);
        verify(eventPublisher).publish(any(RealNameRejectedEvent.class));
        verify(userRepository, never()).update(any());
    }

    @Test
    @DisplayName("auditing a missing apply throws REAL_NAME_APPLY_NOT_FOUND")
    void audit_missing() {
        when(realNameApplyRepository.findById(9L)).thenReturn(Optional.empty());
        BusinessException ex = assertThrows(BusinessException.class,
                () -> service.audit(new AuditRealNameCommand(9L, true, null)));
        assertThat(ex.getCode()).isEqualTo(UserErrorCode.REAL_NAME_APPLY_NOT_FOUND.getCode());
    }
}
