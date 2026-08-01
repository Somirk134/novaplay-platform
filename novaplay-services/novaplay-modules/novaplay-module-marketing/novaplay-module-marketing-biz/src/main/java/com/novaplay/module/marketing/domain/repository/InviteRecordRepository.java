package com.novaplay.module.marketing.domain.repository;

import com.novaplay.module.marketing.domain.model.InviteRecord;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface InviteRecordRepository {

    Optional<InviteRecord> findById(Long id);

    Optional<InviteRecord> findByInviteCode(String inviteCode);

    Optional<InviteRecord> findByInviteeId(Long inviteeId);

    long countByInviterSince(Long inviterId, LocalDateTime since);

    List<InviteRecord> findByInviterId(Long inviterId, String status, int offset, int limit);

    long countByInviterId(Long inviterId, String status);

    InviteRecord save(InviteRecord record);

    void update(InviteRecord record);
}
