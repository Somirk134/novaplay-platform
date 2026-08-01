package com.novaplay.module.social.api.event;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class LikeChangedEvent implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String eventId;
    private String targetType;
    private Long targetId;
    private Long userId;
    private Boolean liked;
    private Long likeCount;
    private java.time.LocalDateTime timestamp;
}
