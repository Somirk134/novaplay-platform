package com.novaplay.module.governance.domain.model;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ReviewTag {
    private Long id;
    private Long reviewId;
    private String tagCode;
}
