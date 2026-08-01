package com.novaplay.module.operation.domain.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CampaignParticipant {
    private Long id;
    private Long campaignId;
    private Long userId;
    private String joinSource;
    private LocalDateTime joinAt;
    private String status;
    private String rewardRef;
}
