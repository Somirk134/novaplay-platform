package com.novaplay.module.operation.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CampaignDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long campaignId;
    private String campaignCode;
    private String title;
    private String description;
    private String campaignType;
    private String coverUrl;
    private java.time.LocalDateTime startAt;
    private java.time.LocalDateTime endAt;
    private String status;
    private Long participantCount;
    private String ruleSummary;
    private List<CampaignRuleDTO> rules;
    private List<PrizeDTO> prizes;
}
