package com.novaplay.module.operation.domain.model;

import com.novaplay.module.operation.domain.enums.CampaignType;
import com.novaplay.module.operation.domain.model.vo.TimeWindow;
import java.time.LocalDateTime;

public final class CampaignFactory {
    private CampaignFactory() {}

    public static Campaign create(String campaignCode, String title, String description,
                                  String campaignType, String coverUrl,
                                  LocalDateTime startAt, LocalDateTime endAt) {
        return Campaign.create(campaignCode, title, description,
                CampaignType.from(campaignType), coverUrl, TimeWindow.of(startAt, endAt));
    }
}
