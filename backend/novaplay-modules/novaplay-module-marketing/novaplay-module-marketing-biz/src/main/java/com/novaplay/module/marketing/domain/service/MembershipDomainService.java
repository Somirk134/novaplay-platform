package com.novaplay.module.marketing.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.marketing.domain.enums.MarketingErrorCode;
import com.novaplay.module.marketing.domain.model.Membership;
import com.novaplay.module.marketing.domain.repository.MembershipRepository;

import java.util.Optional;

public class MembershipDomainService {
    private final MembershipRepository membershipRepository;

    public MembershipDomainService(MembershipRepository membershipRepository) {
        this.membershipRepository = membershipRepository;
    }

    public Membership require(Long id) {
        return membershipRepository.findById(id)
                .orElseThrow(() -> new BusinessException(MarketingErrorCode.MEMBERSHIP_NOT_FOUND));
    }

    public Optional<Membership> findActive(Long userId) {
        return membershipRepository.findActiveByUserId(userId);
    }

    public void assertNoActiveMembership(Long userId) {
        membershipRepository.findActiveByUserId(userId).ifPresent(m -> {
            throw new BusinessException(MarketingErrorCode.MEMBERSHIP_ALREADY_ACTIVE);
        });
    }
}
