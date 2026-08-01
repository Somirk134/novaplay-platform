package com.novaplay.module.operation.domain.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CampaignRule {
    private Long id;
    private Long campaignId;
    private String ruleCode;
    private String ruleType;
    private String ruleExprJson;
    private int sortOrder;
    private String status;
}
