package com.novaplay.module.social.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class UserSocialStatisticsDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long userId;
    private Long followingCount;
    private Long followersCount;
    private Long postCount;
}
