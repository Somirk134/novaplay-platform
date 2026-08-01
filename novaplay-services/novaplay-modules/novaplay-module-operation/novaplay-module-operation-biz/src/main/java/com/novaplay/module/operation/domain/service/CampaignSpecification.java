package com.novaplay.module.operation.domain.service;

import com.novaplay.module.operation.domain.enums.CampaignStatus;
import com.novaplay.module.operation.domain.model.Campaign;
import java.time.LocalDateTime;

public final class CampaignSpecification {
    private CampaignSpecification() {}

    public static boolean isOnline(Campaign campaign, LocalDateTime now) {
        return campaign != null && !campaign.isDeleted()
                && campaign.getStatus() == CampaignStatus.ONLINE
                && campaign.getTimeWindow() != null
                && campaign.getTimeWindow().contains(now);
    }
}
