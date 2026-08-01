package com.novaplay.module.studio.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.common.id.IdService;
import com.novaplay.module.studio.application.command.*;
import com.novaplay.module.studio.domain.enums.MemberRole;
import com.novaplay.module.studio.domain.enums.StudioErrorCode;
import com.novaplay.module.studio.domain.event.*;
import com.novaplay.module.studio.domain.gateway.CompanionGateway;
import com.novaplay.module.studio.domain.gateway.StudioCacheGateway;
import com.novaplay.module.studio.domain.model.*;
import com.novaplay.module.studio.domain.model.vo.*;
import com.novaplay.module.studio.domain.repository.StudioApplyRepository;
import com.novaplay.module.studio.domain.repository.StudioMemberRepository;
import com.novaplay.module.studio.domain.repository.StudioRepository;
import com.novaplay.module.studio.domain.service.StudioDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class StudioApplicationService {

    private static final String STUDIO_NO_PREFIX = "S";

    private final StudioRepository studioRepository;
    private final StudioApplyRepository applyRepository;
    private final StudioMemberRepository memberRepository;
    private final StudioDomainService studioDomainService;
    private final CompanionGateway companionGateway;
    private final StudioCacheGateway cacheGateway;
    private final DomainEventPublisher eventPublisher;
    private final IdService idService;
    private final Clock clock;

    @Transactional(rollbackFor = Exception.class)
    public Long apply(ApplyStudioCommand cmd) {
        studioDomainService.assertCanApply(cmd.getUserId());
        String applyNo = STUDIO_NO_PREFIX + idService.nextIdStr();
        StudioApply apply = StudioApply.submit(cmd.getUserId(), applyNo, cmd.getStudioName(), cmd.getApplyReason());
        apply = applyRepository.save(apply);
        return apply.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void cancelApply(Long userId) {
        StudioApply apply = applyRepository.findPendingByUserId(userId)
                .orElseThrow(() -> new BusinessException(StudioErrorCode.APPLY_NOT_FOUND));
        apply.cancel();
        applyRepository.update(apply);
    }

    @Transactional(rollbackFor = Exception.class)
    public Long reapply(ApplyStudioCommand cmd) {
        return apply(cmd);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateProfile(UpdateProfileCommand cmd) {
        Studio studio = requireStudio(cmd.getStudioId());
        if (cmd.getStudioName() != null || cmd.getIntro() != null) {
            studio.updateProfile(StudioName.ofNullable(cmd.getStudioName()), Intro.ofNullable(cmd.getIntro()));
        }
        if (cmd.getLogoUrl() != null) {
            studio.updateLogo(LogoUrl.ofNullable(cmd.getLogoUrl()));
        }
        if (cmd.getCoverUrl() != null) {
            studio.updateCover(CoverUrl.ofNullable(cmd.getCoverUrl()));
        }
        studioRepository.update(studio);
        cacheGateway.evictDetail(studio.getId());
        eventPublisher.publish(new StudioProfileChangedEvent(studio.getId()));
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateNotice(UpdateNoticeCommand cmd) {
        Studio studio = requireStudio(cmd.getStudioId());
        studio.updateNotice(Notice.ofNullable(cmd.getNotice()));
        studioRepository.update(studio);
        cacheGateway.evictDetail(studio.getId());
        cacheGateway.evictNotice(studio.getId());
        eventPublisher.publish(new StudioNoticeChangedEvent(studio.getId()));
    }

    @Transactional(rollbackFor = Exception.class)
    public void audit(AuditStudioCommand cmd) {
        StudioApply apply = applyRepository.findById(cmd.getApplyId())
                .orElseThrow(() -> new BusinessException(StudioErrorCode.APPLY_NOT_FOUND));
        LocalDateTime now = LocalDateTime.now(clock);
        if (cmd.isApproved()) {
            String studioNo = STUDIO_NO_PREFIX + idService.nextIdStr();
            Studio studio = StudioFactory.createPending(apply.getUserId(), StudioNo.of(studioNo),
                    StudioName.ofNullable(apply.getStudioName()));
            studio = studioRepository.save(studio);
            studio.approve(now);
            studioRepository.update(studio);
            apply.approve(studio.getId(), now);
            applyRepository.update(apply);

            Long companionId = companionGateway.getCompanionIdByUserId(apply.getUserId());
            if (companionId != null) {
                StudioMember owner = StudioMember.join(studio.getId(), companionId, apply.getUserId(),
                        MemberRole.OWNER, 0, now);
                memberRepository.save(owner);
                studio.incrementMemberCount();
                studioRepository.update(studio);
            }

            eventPublisher.publish(new StudioCreatedEvent(studio.getId(), apply.getUserId()));
            eventPublisher.publish(new StudioApprovedEvent(studio.getId(), apply.getUserId()));
        } else {
            apply.reject(cmd.getRejectReason(), now);
            applyRepository.update(apply);
            eventPublisher.publish(new StudioRejectedEvent(apply.getId(), apply.getUserId()));
        }
        cacheGateway.evictRecommend();
        cacheGateway.evictHot();
    }

    @Transactional(rollbackFor = Exception.class)
    public void enable(Long studioId) {
        Studio studio = requireStudio(studioId);
        studio.enable();
        studioRepository.update(studio);
        cacheGateway.evictDetail(studioId);
        eventPublisher.publish(new StudioEnabledEvent(studioId));
    }

    @Transactional(rollbackFor = Exception.class)
    public void disable(Long studioId) {
        Studio studio = requireStudio(studioId);
        studio.disable();
        studioRepository.update(studio);
        cacheGateway.evictDetail(studioId);
        eventPublisher.publish(new StudioDisabledEvent(studioId));
    }

    @Transactional(rollbackFor = Exception.class)
    public void ban(BanStudioCommand cmd) {
        Studio studio = requireStudio(cmd.getStudioId());
        studio.ban(cmd.getReason());
        studioRepository.update(studio);
        cacheGateway.evictDetail(cmd.getStudioId());
        eventPublisher.publish(new StudioDisabledEvent(cmd.getStudioId()));
    }

    @Transactional(rollbackFor = Exception.class)
    public void restore(Long studioId) {
        Studio studio = requireStudio(studioId);
        studio.restore();
        studioRepository.update(studio);
        cacheGateway.evictDetail(studioId);
        eventPublisher.publish(new StudioEnabledEvent(studioId));
    }

    @Transactional(rollbackFor = Exception.class)
    public void dissolve(Long studioId) {
        Studio studio = requireStudio(studioId);
        studio.dissolve();
        studioRepository.update(studio);
        cacheGateway.evictDetail(studioId);
        cacheGateway.evictRecommend();
        cacheGateway.evictHot();
    }

    private Studio requireStudio(Long studioId) {
        return studioRepository.findById(studioId)
                .orElseThrow(() -> new BusinessException(StudioErrorCode.STUDIO_NOT_FOUND));
    }
}
