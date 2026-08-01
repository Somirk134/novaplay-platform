package com.novaplay.module.operation.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class CampaignPrizeIssuedEvent extends AbstractDomainEvent {
    private final Long campaignId;
    private final String prizeCode;
    private final Long userId;

    public CampaignPrizeIssuedEvent(Long campaignId, String prizeCode, Long userId) {
        this.campaignId = campaignId;
        this.prizeCode = prizeCode;
        this.userId = userId;
    }

    @Override public String getAggregateId() { return String.valueOf(campaignId); }
    @Override public String getAggregateType() { return "Campaign"; }
}
