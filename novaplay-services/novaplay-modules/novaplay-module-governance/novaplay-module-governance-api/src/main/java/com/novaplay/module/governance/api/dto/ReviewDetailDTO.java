package com.novaplay.module.governance.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ReviewDetailDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long reviewId;
    private Long orderId;
    private Long userId;
    private Long companionId;
    private Long studioId;
    private BigDecimal overallScore;
    private String content;
    private String status;
    private Boolean isAnonymous;
    private List<ReviewDimensionDTO> dimensions;
    private List<ReviewTagDTO> tags;
    private List<ReviewMediaDTO> media;
    private ReviewAppendDTO append;
    private ReviewReplyDTO reply;
    private Integer likeCount;
    private Integer imageCount;
    private LocalDateTime createdAt;
    private LocalDateTime appendTime;
}
