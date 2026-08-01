package com.novaplay.module.marketing.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.marketing.domain.enums.MarketingErrorCode;
import com.novaplay.module.marketing.domain.model.InviteRecord;
import com.novaplay.module.marketing.domain.repository.InviteRecordRepository;

import java.util.Optional;

public class InviteDomainService {
    private final InviteRecordRepository inviteRecordRepository;

    public InviteDomainService(InviteRecordRepository inviteRecordRepository) {
        this.inviteRecordRepository = inviteRecordRepository;
    }

    public InviteRecord require(Long id) {
        return inviteRecordRepository.findById(id)
                .orElseThrow(() -> new BusinessException(MarketingErrorCode.COUPON_NOT_FOUND));
    }

    public InviteRecord requireByCode(String inviteCode) {
        return inviteRecordRepository.findByInviteCode(inviteCode)
                .orElseThrow(() -> new BusinessException(MarketingErrorCode.COUPON_NOT_FOUND));
    }

    public Optional<InviteRecord> findByInviteeId(Long inviteeId) {
        return inviteRecordRepository.findByInviteeId(inviteeId);
    }
}
