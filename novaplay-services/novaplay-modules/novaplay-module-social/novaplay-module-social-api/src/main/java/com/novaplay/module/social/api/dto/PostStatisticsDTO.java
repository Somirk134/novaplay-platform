package com.novaplay.module.social.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class PostStatisticsDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long postId;
    private Long likeCount;
    private Long commentCount;
    private Long favoriteCount;
    private Long shareCount;
    private Long viewCount;
}
