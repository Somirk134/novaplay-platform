package com.novaplay.module.social.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class PostDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long postId;
    private Long authorId;
    private String content;
    private String status;
    private String visibility;
    private String auditStatus;
    private java.util.List<PostMediaDTO> media;
    private java.util.List<Long> topicIds;
    private Long gameId;
    private Long companionId;
    private Long studioId;
    private Long likeCount;
    private Long commentCount;
    private Long favoriteCount;
    private Long shareCount;
    private Long viewCount;
    private String coverUrl;
    private java.time.LocalDateTime publishedAt;
    private java.time.LocalDateTime createdAt;
}
