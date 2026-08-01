package com.novaplay.module.companion.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.common.id.IdService;
import com.novaplay.module.companion.application.command.*;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import com.novaplay.module.companion.domain.event.*;
import com.novaplay.module.companion.domain.gateway.CompanionCacheGateway;
import com.novaplay.module.companion.domain.model.*;
import com.novaplay.module.companion.domain.model.vo.*;
import com.novaplay.module.companion.domain.repository.*;
import com.novaplay.module.companion.domain.service.CompanionDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CompanionApplicationService {

    private static final String COMPANION_NO_PREFIX = "C";

    private final CompanionRepository companionRepository;
    private final CompanionApplyRepository applyRepository;
    private final OnlineStatusRepository onlineStatusRepository;
    private final AcceptStatusRepository acceptStatusRepository;
    private final CompanionStatisticsRepository statisticsRepository;
    private final CompanionDomainService companionDomainService;
    private final CompanionCacheGateway cacheGateway;
    private final DomainEventPublisher eventPublisher;
    private final IdService idService;
    private final Clock clock;

    @Transactional(rollbackFor = Exception.class)
    public Long apply(ApplyCompanionCommand cmd) {
        companionDomainService.assertCanApply(cmd.getUserId());
        String applyNo = COMPANION_NO_PREFIX + idService.nextIdStr();
        CompanionApply apply = CompanionApply.submit(cmd.getUserId(), applyNo,
                cmd.getApplyReason(), true);
        apply = applyRepository.save(apply);
        eventPublisher.publish(new CompanionApplySubmittedEvent(apply.getId(), cmd.getUserId()));
        return apply.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void cancelApply(Long userId) {
        CompanionApply apply = applyRepository.findPendingByUserId(userId)
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.APPLY_NOT_FOUND));
        apply.cancel();
        applyRepository.update(apply);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateProfile(UpdateProfileCommand cmd) {
        Companion companion = companionRepository.findById(cmd.getCompanionId())
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.COMPANION_NOT_FOUND));
        if (cmd.getIntro() != null) companion.updateIntro(Intro.ofNullable(cmd.getIntro()));
        if (cmd.getAvatarUrl() != null) companion.updateAvatar(AvatarUrl.ofNullable(cmd.getAvatarUrl()));
        if (cmd.getCoverUrl() != null) companion.updateCover(CoverUrl.ofNullable(cmd.getCoverUrl()));
        if (cmd.getVoiceUrl() != null) companion.updateVoice(VoiceUrl.ofNullable(cmd.getVoiceUrl()), cmd.getVoiceOssId());
        companionRepository.update(companion);
        cacheGateway.evictProfile(companion.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void audit(AuditCompanionCommand cmd) {
        CompanionApply apply = applyRepository.findById(cmd.getApplyId())
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.APPLY_NOT_FOUND));
        LocalDateTime now = LocalDateTime.now(clock);
        if (cmd.isApproved()) {
            String companionNo = COMPANION_NO_PREFIX + idService.nextIdStr();
            Companion companion = CompanionFactory.createPending(apply.getUserId(), CompanionNo.of(companionNo));
            companion = companionRepository.save(companion);
            companion.approve(now);
            companionRepository.update(companion);
            apply.approve(companion.getId(), now);
            applyRepository.update(apply);
            onlineStatusRepository.save(OnlineStatus.offline(companion.getId()));
            acceptStatusRepository.save(AcceptStatus.defaults(companion.getId()));
            statisticsRepository.save(CompanionStatistics.empty(companion.getId()));
            eventPublisher.publish(new CompanionApprovedEvent(companion.getId(), apply.getUserId()));
        } else {
            apply.reject(cmd.getRejectReason(), now);
            applyRepository.update(apply);
            eventPublisher.publish(new CompanionRejectedEvent(apply.getId(), apply.getUserId()));
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void ban(BanCompanionCommand cmd) {
        Companion companion = companionRepository.findById(cmd.getCompanionId())
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.COMPANION_NOT_FOUND));
        companion.ban(cmd.getReason(), LocalDateTime.now(clock));
        companionRepository.update(companion);
        cacheGateway.evictProfile(companion.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void restore(Long companionId) {
        Companion companion = companionRepository.findById(companionId)
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.COMPANION_NOT_FOUND));
        companion.restore();
        companionRepository.update(companion);
        cacheGateway.evictProfile(companionId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void quit(Long companionId) {
        Companion companion = companionRepository.findById(companionId)
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.COMPANION_NOT_FOUND));
        companion.quit();
        companionRepository.update(companion);
        eventPublisher.publish(new CompanionQuitEvent(companionId, companion.getUserId()));
        cacheGateway.evictProfile(companionId);
    }

    @Transactional(rollbackFor = Exception.class)
    public Long reapply(ApplyCompanionCommand cmd) {
        Companion companion = companionRepository.findByUserId(cmd.getUserId())
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.COMPANION_NOT_FOUND));
        companion.reapply();
        companionRepository.update(companion);
        return apply(cmd);
    }
}
