package com.novaplay.module.governance.domain.model;

import com.novaplay.module.governance.domain.enums.MediaType;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ReviewMedia {
    private Long id;
    private Long reviewId;
    private MediaType mediaType;
    private Long ossFileId;
    private String mediaUrl;
    private String thumbUrl;
    private Integer durationSec;
    private Integer sortOrder;
}
