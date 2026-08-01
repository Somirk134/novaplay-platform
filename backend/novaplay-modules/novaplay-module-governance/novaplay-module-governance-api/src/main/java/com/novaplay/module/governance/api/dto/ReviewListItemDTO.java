package com.novaplay.module.governance.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ReviewListItemDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long reviewId;
    private BigDecimal overallScore;
    private String content;
    private List<ReviewTagDTO> tags;
    private Boolean isAnonymous;
    private Integer likeCount;
    private Boolean hasMedia;
    private Boolean hasReply;
    private LocalDateTime createdAt;
}
