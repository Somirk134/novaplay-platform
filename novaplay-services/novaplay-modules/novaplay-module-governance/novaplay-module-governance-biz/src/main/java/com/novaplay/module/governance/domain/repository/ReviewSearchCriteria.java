package com.novaplay.module.governance.domain.repository;

import com.novaplay.module.governance.domain.enums.ReviewStatus;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ReviewSearchCriteria {
    private Long companionId;
    private Long studioId;
    private Long userId;
    private ReviewStatus status;
    private String sort;
}
