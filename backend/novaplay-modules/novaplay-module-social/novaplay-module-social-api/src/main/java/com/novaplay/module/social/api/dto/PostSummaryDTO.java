package com.novaplay.module.social.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class PostSummaryDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long postId;
    private Long authorId;
    private String content;
    private String status;
    private String visibility;
    private String coverUrl;
    private Long likeCount;
    private Long commentCount;
    private Long favoriteCount;
    private java.time.LocalDateTime publishedAt;
}
