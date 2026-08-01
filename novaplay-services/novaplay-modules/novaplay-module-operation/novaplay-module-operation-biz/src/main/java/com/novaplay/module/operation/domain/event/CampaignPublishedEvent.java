package com.novaplay.module.operation.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class CampaignPublishedEvent extends AbstractDomainEvent {
    private final Long campaignId;
    private final String campaignCode;

    public CampaignPublishedEvent(Long campaignId, String campaignCode) {
        this.campaignId = campaignId;
        this.campaignCode = campaignCode;
    }

    @Override public String getAggregateId() { return String.valueOf(campaignId); }
    @Override public String getAggregateType() { return "Campaign"; }
}
