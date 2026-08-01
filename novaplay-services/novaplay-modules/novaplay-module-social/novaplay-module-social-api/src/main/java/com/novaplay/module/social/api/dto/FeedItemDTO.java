package com.novaplay.module.social.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class FeedItemDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String feedType;
    private Long ownerId;
    private Long postId;
    private Long authorId;
    private Long score;
    private java.time.LocalDateTime publishedAt;
}
