package com.novaplay.module.social.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class PostMediaDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long mediaId;
    private String mediaType;
    private Long ossFileId;
    private String mediaUrl;
    private String coverUrl;
    private Integer width;
    private Integer height;
    private Integer durationMs;
    private Integer sortOrder;
}
