package com.novaplay.module.companion.application.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CompanionApplyListItemDTO {
    private Long applyId;
    private String applyNo;
    private Long userId;
    private Long companionId;
    private String applyReason;
    private boolean realNameVerified;
    private String status;
    private String rejectReason;
    private int materialCount;
}
