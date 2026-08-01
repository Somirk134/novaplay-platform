package com.novaplay.module.governance.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
public class CreateReviewRequestDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long orderId;
    private Long userId;
    private BigDecimal overallScore;
    private List<ReviewDimensionDTO> dimensions;
    private List<ReviewTagDTO> tags;
    private List<ReviewMediaDTO> media;
    private String content;
    private Boolean isAnonymous;
}
