package com.novaplay.module.social.api.event;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class FollowChangedEvent implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String eventId;
    private Long followerId;
    private String followType;
    private Long followTargetId;
    private Boolean followed;
    private Boolean isMutual;
    private java.time.LocalDateTime timestamp;
}
