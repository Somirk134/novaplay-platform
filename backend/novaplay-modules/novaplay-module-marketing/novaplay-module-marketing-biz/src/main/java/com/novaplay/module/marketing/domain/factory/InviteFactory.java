package com.novaplay.module.marketing.domain.factory;

import com.novaplay.module.marketing.domain.model.InviteRecord;

import java.time.LocalDateTime;
import java.util.UUID;

public final class InviteFactory {

    private InviteFactory() {
    }

    public static InviteRecord create(Long inviterId, String channel, LocalDateTime invitedAt) {
        String inviteCode = "INV" + UUID.randomUUID().toString().replace("-", "").substring(0, 13).toUpperCase();
        return InviteRecord.create(inviterId, inviteCode, channel, invitedAt);
    }
}
