package com.novaplay.module.governance.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class ReviewMediaDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String mediaType;
    private Long ossFileId;
    private String mediaUrl;
    private String thumbUrl;
    private Integer durationSec;
    private Integer sortOrder;
}
