package com.novaplay.module.governance.domain.model;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ReviewLike {
    private Long id;
    private Long reviewId;
    private Long userId;
    private boolean liked;
}
