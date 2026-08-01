package com.novaplay.module.operation.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
public class CreateCampaignCommand implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String campaignCode;
    private String title;
    private String description;
    private String campaignType;
    private String coverUrl;
    private TimeWindowDTO timeWindow;
    private List<CampaignRuleDTO> rules;
    private List<PrizeDTO> prizes;
}
