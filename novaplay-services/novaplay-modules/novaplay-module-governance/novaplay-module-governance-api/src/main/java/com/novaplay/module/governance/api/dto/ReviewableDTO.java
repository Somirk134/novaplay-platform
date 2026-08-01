package com.novaplay.module.governance.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class ReviewableDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private boolean canReview;
    private boolean canAppend;
    private Long existingReviewId;
    private String reason;
}
