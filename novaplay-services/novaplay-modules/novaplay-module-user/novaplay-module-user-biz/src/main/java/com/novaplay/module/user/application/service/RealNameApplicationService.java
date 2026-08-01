package com.novaplay.module.user.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.user.application.assembler.UserAssembler;
import com.novaplay.module.user.application.command.AuditRealNameCommand;
import com.novaplay.module.user.application.command.RealNameApplyCommand;
import com.novaplay.module.user.application.dto.RealNameApplyDTO;
import com.novaplay.module.user.application.support.UserFinder;
import com.novaplay.module.user.domain.enums.CreditChangeType;
import com.novaplay.module.user.domain.enums.UserErrorCode;
import com.novaplay.module.user.domain.event.CreditChangedEvent;
import com.novaplay.module.user.domain.event.RealNameAppliedEvent;
import com.novaplay.module.user.domain.event.RealNameApprovedEvent;
import com.novaplay.module.user.domain.event.RealNameRejectedEvent;
import com.novaplay.module.user.domain.model.RealNameApply;
import com.novaplay.module.user.domain.model.User;
import com.novaplay.module.user.domain.model.vo.IdCardNo;
import com.novaplay.module.user.domain.model.vo.RealName;
import com.novaplay.module.user.domain.repository.RealNameApplyRepository;
import com.novaplay.module.user.domain.repository.UserRepository;
import com.novaplay.module.user.domain.service.CreditPolicy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;

/**
 * Real-name verification flow (实名认证): submit, query and the audit
 * transition. Only the business flow ships in this phase - the
 * back-office audit UI belongs to the admin phase.
 */
@Service
@RequiredArgsConstructor
public class RealNameApplicationService {

    private final RealNameApplyRepository realNameApplyRepository;
    private final UserRepository userRepository;
    private final UserFinder userFinder;
    private final UserAssembler userAssembler;
    private final CreditPolicy creditPolicy;
    private final DomainEventPublisher eventPublisher;
    private final Clock clock;

    /**
     * 实名认证申请.
     */
    @Transactional(rollbackFor = Exception.class)
    public RealNameApplyDTO apply(Long userId, RealNameApplyCommand command) {
        User user = userFinder.loadUser(userId);
        user.assertActive();
        if (user.isRealNamed()) {
            throw new BusinessException(UserErrorCode.REAL_NAME_ALREADY_VERIFIED);
        }
        realNameApplyRepository.findLatestByUserId(userId)
                .filter(RealNameApply::isPending)
                .ifPresent(pending -> {
                    throw new BusinessException(UserErrorCode.REAL_NAME_APPLY_PENDING);
                });
        IdCardNo idCard = IdCardNo.of(command.idCardNo());
        if (realNameApplyRepository.existsApprovedByIdCard(idCard)) {
            throw new BusinessException(UserErrorCode.ID_CARD_ALREADY_BOUND);
        }
        RealNameApply apply = realNameApplyRepository.save(
                RealNameApply.submit(userId, RealName.of(command.realName()), idCard));
        eventPublisher.publish(new RealNameAppliedEvent(userId, apply.getId()));
        return userAssembler.toRealNameApplyDTO(apply);
    }

    /**
     * 查询实名认证：the newest apply, {@code null} when never applied.
     */
    public RealNameApplyDTO getMyApply(Long userId) {
        return realNameApplyRepository.findLatestByUserId(userId)
                .map(userAssembler::toRealNameApplyDTO)
                .orElse(null);
    }

    /**
     * Audit outcome transition; approval marks the user real-named and
     * grants the credit bonus (003 §15).
     */
    @Transactional(rollbackFor = Exception.class)
    public void audit(AuditRealNameCommand command) {
        RealNameApply apply = realNameApplyRepository.findById(command.applyId())
                .orElseThrow(() -> new BusinessException(UserErrorCode.REAL_NAME_APPLY_NOT_FOUND));
        if (command.approved()) {
            approve(apply);
        } else {
            apply.reject(command.rejectReason());
            realNameApplyRepository.update(apply);
            eventPublisher.publish(new RealNameRejectedEvent(
                    apply.getUserId(), apply.getId(), command.rejectReason()));
        }
    }

    private void approve(RealNameApply apply) {
        apply.approve(LocalDateTime.now(clock));
        realNameApplyRepository.update(apply);

        User user = userFinder.loadUser(apply.getUserId());
        int before = user.getCreditScore().value();
        user.markRealNamed();
        user.increaseCredit(creditPolicy.realNameBonus());
        userRepository.update(user);

        eventPublisher.publish(new RealNameApprovedEvent(user.getId(), apply.getId()));
        eventPublisher.publish(new CreditChangedEvent(
                user.getId(), CreditChangeType.INCREASE,
                before, user.getCreditScore().value(), "实名认证奖励"));
    }
}
