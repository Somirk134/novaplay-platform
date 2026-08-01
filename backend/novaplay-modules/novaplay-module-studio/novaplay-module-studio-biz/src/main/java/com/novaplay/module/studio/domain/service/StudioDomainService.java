package com.novaplay.module.studio.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.studio.domain.enums.StudioErrorCode;
import com.novaplay.module.studio.domain.gateway.CompanionGateway;
import com.novaplay.module.studio.domain.gateway.UserGateway;
import com.novaplay.module.studio.domain.repository.StudioApplyRepository;
import com.novaplay.module.studio.domain.repository.StudioMemberRepository;
import com.novaplay.module.studio.domain.repository.StudioRepository;

public class StudioDomainService {

    private final StudioRepository studioRepository;
    private final StudioApplyRepository applyRepository;
    private final StudioMemberRepository memberRepository;
    private final UserGateway userGateway;
    private final CompanionGateway companionGateway;

    public StudioDomainService(StudioRepository studioRepository,
                               StudioApplyRepository applyRepository,
                               StudioMemberRepository memberRepository,
                               UserGateway userGateway,
                               CompanionGateway companionGateway) {
        this.studioRepository = studioRepository;
        this.applyRepository = applyRepository;
        this.memberRepository = memberRepository;
        this.userGateway = userGateway;
        this.companionGateway = companionGateway;
    }

    public void assertCanApply(Long userId) {
        if (!userGateway.isActive(userId)) {
            throw new BusinessException(StudioErrorCode.USER_NOT_ACTIVE);
        }
        if (!userGateway.isRealNameVerified(userId)) {
            throw new BusinessException(StudioErrorCode.USER_NOT_REAL_NAMED);
        }
        if (studioRepository.existsByOwnerId(userId)) {
            throw new BusinessException(StudioErrorCode.STUDIO_ALREADY_EXISTS);
        }
        applyRepository.findPendingByUserId(userId).ifPresent(a -> {
            throw new BusinessException(StudioErrorCode.APPLY_ALREADY_EXISTS);
        });
    }

    public void assertCompanionJoinable(Long companionId) {
        if (!companionGateway.isCertified(companionId)) {
            throw new BusinessException(StudioErrorCode.COMPANION_NOT_CERTIFIED);
        }
        memberRepository.findActiveByCompanionId(companionId).ifPresent(m -> {
            throw new BusinessException(StudioErrorCode.MEMBER_ALREADY_EXISTS);
        });
    }
}
