package com.novaplay.module.operation.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class CampaignSummaryDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long campaignId;
    private String campaignCode;
    private String title;
    private String campaignType;
    private String coverUrl;
    private String status;
    private java.time.LocalDateTime startAt;
    private java.time.LocalDateTime endAt;
}
