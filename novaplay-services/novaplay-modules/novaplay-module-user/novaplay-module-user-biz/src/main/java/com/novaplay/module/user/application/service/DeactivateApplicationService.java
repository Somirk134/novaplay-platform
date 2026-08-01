package com.novaplay.module.user.application.service;

import com.novaplay.common.cache.CacheService;
import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.user.application.assembler.UserAssembler;
import com.novaplay.module.user.application.command.DeactivateCommand;
import com.novaplay.module.user.application.dto.DeactivateApplyDTO;
import com.novaplay.module.user.application.support.UserCacheKeys;
import com.novaplay.module.user.application.support.UserFinder;
import com.novaplay.module.user.domain.enums.UserErrorCode;
import com.novaplay.module.user.domain.event.UserDeactivatedEvent;
import com.novaplay.module.user.domain.gateway.AccountGateway;
import com.novaplay.module.user.domain.model.DeactivateApply;
import com.novaplay.module.user.domain.model.User;
import com.novaplay.module.user.domain.repository.DeactivateApplyRepository;
import com.novaplay.module.user.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;

/**
 * Account deactivation use cases (注销账号): apply starts a 7-day
 * cooling period, cancel aborts it, confirm (after cooling) deactivates
 * the user, kicks the identity session out and publishes the event.
 */
@Service
@RequiredArgsConstructor
public class DeactivateApplicationService {

    private final DeactivateApplyRepository deactivateApplyRepository;
    private final UserRepository userRepository;
    private final UserFinder userFinder;
    private final UserAssembler userAssembler;
    private final AccountGateway accountGateway;
    private final CacheService cacheService;
    private final DomainEventPublisher eventPublisher;
    private final Clock clock;

    /**
     * 注销申请（进入冷静期）.
     */
    @Transactional
    public DeactivateApplyDTO apply(Long userId, DeactivateCommand command) {
        User user = userFinder.loadUser(userId);
        user.assertActive();
        deactivateApplyRepository.findOngoingByUserId(userId).ifPresent(existing -> {
            throw new BusinessException(UserErrorCode.DEACTIVATE_APPLY_EXISTS);
        });
        DeactivateApply apply = DeactivateApply.submit(
                userId, command.reason(), LocalDateTime.now(clock));
        apply = deactivateApplyRepository.save(apply);
        return userAssembler.toDeactivateApplyDTO(apply);
    }

    /**
     * 撤销注销申请（冷静期内）.
     */
    @Transactional
    public void cancel(Long userId) {
        DeactivateApply apply = deactivateApplyRepository.findOngoingByUserId(userId)
                .orElseThrow(() -> new BusinessException(UserErrorCode.DEACTIVATE_APPLY_NOT_FOUND));
        apply.cancel();
        deactivateApplyRepository.update(apply);
    }

    /**
     * 冷静期结束后确认注销：完成申请、注销用户、踢出登录态、发布事件.
     */
    @Transactional
    public void confirm(Long userId) {
        DeactivateApply apply = deactivateApplyRepository.findOngoingByUserId(userId)
                .orElseThrow(() -> new BusinessException(UserErrorCode.DEACTIVATE_APPLY_NOT_FOUND));
        apply.complete(LocalDateTime.now(clock));

        User user = userFinder.loadUser(userId);
        user.deactivate();
        userRepository.update(user);
        deactivateApplyRepository.update(apply);

        accountGateway.kickout(user.getAccountId());
        eventPublisher.publish(new UserDeactivatedEvent(userId, user.getAccountId()));
        cacheService.delete(UserCacheKeys.profile(userId));
        cacheService.delete(UserCacheKeys.homepage(userId));
    }

    /**
     * 查询当前注销申请状态；无进行中的申请返回 {@code null}.
     */
    public DeactivateApplyDTO getStatus(Long userId) {
        return deactivateApplyRepository.findOngoingByUserId(userId)
                .map(userAssembler::toDeactivateApplyDTO)
                .orElse(null);
    }
}
