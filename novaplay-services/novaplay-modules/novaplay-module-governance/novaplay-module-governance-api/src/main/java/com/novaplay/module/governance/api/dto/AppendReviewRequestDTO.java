package com.novaplay.module.governance.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
public class AppendReviewRequestDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long reviewId;
    private Long userId;
    private String content;
    private List<ReviewMediaDTO> media;
}
