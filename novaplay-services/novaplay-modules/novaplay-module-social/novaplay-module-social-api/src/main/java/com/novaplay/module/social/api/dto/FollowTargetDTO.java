package com.novaplay.module.social.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class FollowTargetDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long followerId;
    private String followType;
    private Long followTargetId;
    private Boolean isMutual;
    private java.time.LocalDateTime followedAt;
}
