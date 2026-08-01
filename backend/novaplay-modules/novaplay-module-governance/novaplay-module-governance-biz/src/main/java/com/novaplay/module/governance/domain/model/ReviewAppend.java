package com.novaplay.module.governance.domain.model;

import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
public class ReviewAppend {
    private Long id;
    private Long reviewId;
    private String content;
    private LocalDateTime appendAt;
}
