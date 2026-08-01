package com.novaplay.module.social.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class SocialAdminStatisticsDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long postCount;
    private Long commentCount;
    private Long likeCount;
    private Long followCount;
    private Long topicCount;
    private Long publishedPostCount;
}
