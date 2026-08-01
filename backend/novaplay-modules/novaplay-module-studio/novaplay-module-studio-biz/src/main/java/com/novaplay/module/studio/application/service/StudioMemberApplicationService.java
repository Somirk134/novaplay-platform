package com.novaplay.module.studio.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.studio.application.command.*;
import com.novaplay.module.studio.domain.enums.MemberRole;
import com.novaplay.module.studio.domain.enums.StudioErrorCode;
import com.novaplay.module.studio.domain.event.*;
import com.novaplay.module.studio.domain.gateway.CompanionGateway;
import com.novaplay.module.studio.domain.gateway.StudioCacheGateway;
import com.novaplay.module.studio.domain.model.Studio;
import com.novaplay.module.studio.domain.model.StudioMember;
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
public class StudioMemberApplicationService {

    private final StudioRepository studioRepository;
    private final StudioMemberRepository memberRepository;
    private final StudioDomainService studioDomainService;
    private final CompanionGateway companionGateway;
    private final StudioCacheGateway cacheGateway;
    private final DomainEventPublisher eventPublisher;
    private final Clock clock;

    @Transactional(rollbackFor = Exception.class)
    public void join(JoinMemberCommand cmd) {
        Studio studio = requireStudio(cmd.getStudioId());
        studioDomainService.assertCompanionJoinable(cmd.getCompanionId());
        Long userId = companionGateway.getUserId(cmd.getCompanionId());
        if (userId == null) {
            throw new BusinessException(StudioErrorCode.COMPANION_NOT_FOUND);
        }
        int shareRatio = cmd.getShareRatio() == null ? 0 : cmd.getShareRatio();
        StudioMember member = StudioMember.join(cmd.getStudioId(), cmd.getCompanionId(), userId,
                MemberRole.MEMBER, shareRatio, LocalDateTime.now(clock));
        memberRepository.save(member);
        studio.incrementMemberCount();
        studioRepository.update(studio);
        cacheGateway.evictMember(cmd.getStudioId());
        eventPublisher.publish(new StudioMemberJoinedEvent(cmd.getStudioId(), cmd.getCompanionId(), userId));
    }

    @Transactional(rollbackFor = Exception.class)
    public void quit(Long studioId, Long companionId) {
        StudioMember member = requireMember(studioId, companionId);
        if (member.isOwner()) {
            throw new BusinessException(StudioErrorCode.INVALID_MEMBER_ROLE);
        }
        member.quit();
        memberRepository.update(member);
        Studio studio = requireStudio(studioId);
        studio.decrementMemberCount();
        studioRepository.update(studio);
        cacheGateway.evictMember(studioId);
        eventPublisher.publish(new StudioMemberQuitEvent(studioId, companionId, member.getUserId()));
    }

    @Transactional(rollbackFor = Exception.class)
    public void remove(Long studioId, Long companionId) {
        StudioMember member = requireMember(studioId, companionId);
        if (member.isOwner()) {
            throw new BusinessException(StudioErrorCode.INVALID_MEMBER_ROLE);
        }
        member.remove();
        memberRepository.update(member);
        Studio studio = requireStudio(studioId);
        studio.decrementMemberCount();
        studioRepository.update(studio);
        cacheGateway.evictMember(studioId);
        eventPublisher.publish(new StudioMemberQuitEvent(studioId, companionId, member.getUserId()));
    }

    @Transactional(rollbackFor = Exception.class)
    public void invite(InviteMemberCommand cmd) {
        requireStudio(cmd.getStudioId());
        studioDomainService.assertCompanionJoinable(cmd.getCompanionId());
        Long userId = companionGateway.getUserId(cmd.getCompanionId());
        if (userId == null) {
            throw new BusinessException(StudioErrorCode.COMPANION_NOT_FOUND);
        }
        MemberRole role = cmd.getRole() == null ? MemberRole.MEMBER : MemberRole.valueOf(cmd.getRole());
        StudioMember member = StudioMember.invite(cmd.getStudioId(), cmd.getCompanionId(), userId, role);
        memberRepository.save(member);
        cacheGateway.evictMember(cmd.getStudioId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void auditMember(Long studioId, Long companionId, boolean approved) {
        StudioMember member = requireMember(studioId, companionId);
        if (approved) {
            member.approve(LocalDateTime.now(clock));
            memberRepository.update(member);
            Studio studio = requireStudio(studioId);
            studio.incrementMemberCount();
            studioRepository.update(studio);
            cacheGateway.evictMember(studioId);
            eventPublisher.publish(new StudioMemberJoinedEvent(studioId, companionId, member.getUserId()));
        } else {
            member.remove();
            memberRepository.update(member);
            cacheGateway.evictMember(studioId);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void changeRole(ChangeRoleCommand cmd) {
        StudioMember member = requireMember(cmd.getStudioId(), cmd.getCompanionId());
        member.changeRole(MemberRole.valueOf(cmd.getRole()));
        memberRepository.update(member);
        cacheGateway.evictMember(cmd.getStudioId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void changeLeader(ChangeLeaderCommand cmd) {
        Studio studio = requireStudio(cmd.getStudioId());
        StudioMember newOwner = requireMember(cmd.getStudioId(), cmd.getNewOwnerCompanionId());
        StudioMember oldOwner = memberRepository.findOwnerByStudioId(cmd.getStudioId())
                .orElseThrow(() -> new BusinessException(StudioErrorCode.MEMBER_NOT_FOUND));
        oldOwner.demoteFromOwner(MemberRole.ADMIN);
        newOwner.promoteToOwner();
        memberRepository.update(oldOwner);
        memberRepository.update(newOwner);
        studio.changeOwner(newOwner.getUserId());
        studioRepository.update(studio);
        cacheGateway.evictMember(cmd.getStudioId());
        eventPublisher.publish(new StudioLeaderChangedEvent(cmd.getStudioId(),
                cmd.getNewOwnerCompanionId(), newOwner.getUserId()));
    }

    @Transactional(rollbackFor = Exception.class)
    public void sortMembers(SortMembersCommand cmd) {
        if (cmd.getItems() == null) {
            return;
        }
        for (SortMembersCommand.MemberSortItem item : cmd.getItems()) {
            StudioMember member = requireMember(cmd.getStudioId(), item.getCompanionId());
            member.updateSortOrder(item.getSortOrder() == null ? 0 : item.getSortOrder());
            memberRepository.update(member);
        }
        cacheGateway.evictMember(cmd.getStudioId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void handleCompanionQuit(Long companionId) {
        memberRepository.findActiveByCompanionId(companionId).ifPresent(member -> {
            member.quit();
            memberRepository.update(member);
            studioRepository.findById(member.getStudioId()).ifPresent(studio -> {
                studio.decrementMemberCount();
                studioRepository.update(studio);
            });
            cacheGateway.evictMember(member.getStudioId());
            eventPublisher.publish(new StudioMemberQuitEvent(member.getStudioId(), companionId, member.getUserId()));
        });
    }

    private Studio requireStudio(Long studioId) {
        return studioRepository.findById(studioId)
                .orElseThrow(() -> new BusinessException(StudioErrorCode.STUDIO_NOT_FOUND));
    }

    private StudioMember requireMember(Long studioId, Long companionId) {
        return memberRepository.findByStudioIdAndCompanionId(studioId, companionId)
                .orElseThrow(() -> new BusinessException(StudioErrorCode.MEMBER_NOT_FOUND));
    }
}
