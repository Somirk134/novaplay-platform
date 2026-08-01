package com.novaplay.module.user.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.user.application.command.AdjustCreditCommand;
import com.novaplay.module.user.application.dto.CreditInfoDTO;
import com.novaplay.module.user.application.support.UserFinder;
import com.novaplay.module.user.domain.enums.CreditChangeType;
import com.novaplay.module.user.domain.enums.UserErrorCode;
import com.novaplay.module.user.domain.event.CreditChangedEvent;
import com.novaplay.module.user.domain.gateway.CreditFreezeGateway;
import com.novaplay.module.user.domain.model.User;
import com.novaplay.module.user.domain.model.vo.CreditScore;
import com.novaplay.module.user.domain.repository.UserRepository;
import com.novaplay.module.user.domain.service.CreditPolicy;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Credit use cases (信用体系): standing query, gain/deduction, freeze and
 * restore. Every mutation raises a {@code CreditChangedEvent}; the
 * authoritative credit ledger lives in the governance domain.
 */
@Service
@RequiredArgsConstructor
public class UserCreditApplicationService {

    private final UserRepository userRepository;
    private final UserFinder userFinder;
    private final CreditFreezeGateway creditFreezeGateway;
    private final CreditPolicy creditPolicy;
    private final DomainEventPublisher eventPublisher;

    /**
     * 信用信息.
     */
    public CreditInfoDTO getCreditInfo(Long userId) {
        User user = userFinder.loadUser(userId);
        return CreditInfoDTO.builder()
                .creditScore(user.getCreditScore().value())
                .frozen(creditFreezeGateway.isFrozen(userId))
                .freezeThreshold(CreditPolicy.FREEZE_THRESHOLD)
                .maxScore(CreditScore.MAX)
                .build();
    }

    /**
     * 加分 / 扣分; a deduction dropping the score to the freeze threshold
     * auto-freezes the credit.
     */
    @Transactional(rollbackFor = Exception.class)
    public void adjust(AdjustCreditCommand command) {
        User user = userFinder.loadUser(command.userId());
        user.assertActive();
        int before = user.getCreditScore().value();
        if (command.increase()) {
            user.increaseCredit(command.points());
        } else {
            user.decreaseCredit(command.points());
        }
        userRepository.update(user);
        int after = user.getCreditScore().value();
        eventPublisher.publish(new CreditChangedEvent(
                user.getId(),
                command.increase() ? CreditChangeType.INCREASE : CreditChangeType.DECREASE,
                before, after, command.reason()));
        if (!command.increase()
                && creditPolicy.shouldFreeze(after)
                && !creditFreezeGateway.isFrozen(user.getId())) {
            doFreeze(user.getId(), after, "信用分低于冻结阈值");
        }
    }

    /**
     * 冻结.
     */
    public void freeze(Long userId, String reason) {
        User user = userFinder.loadUser(userId);
        if (creditFreezeGateway.isFrozen(userId)) {
            throw new BusinessException(UserErrorCode.CREDIT_SCORE_FROZEN);
        }
        doFreeze(userId, user.getCreditScore().value(), reason);
    }

    /**
     * 恢复.
     */
    public void unfreeze(Long userId) {
        User user = userFinder.loadUser(userId);
        if (!creditFreezeGateway.isFrozen(userId)) {
            throw new BusinessException(UserErrorCode.CREDIT_SCORE_NOT_FROZEN);
        }
        creditFreezeGateway.unfreeze(userId);
        int score = user.getCreditScore().value();
        eventPublisher.publish(new CreditChangedEvent(
                userId, CreditChangeType.RESTORE, score, score, "信用解冻"));
    }

    private void doFreeze(Long userId, int score, String reason) {
        creditFreezeGateway.freeze(userId, reason);
        eventPublisher.publish(new CreditChangedEvent(
                userId, CreditChangeType.FREEZE, score, score, reason));
    }
}
