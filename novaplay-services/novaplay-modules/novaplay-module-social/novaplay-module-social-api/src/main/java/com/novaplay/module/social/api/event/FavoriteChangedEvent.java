package com.novaplay.module.social.api.event;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class FavoriteChangedEvent implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String eventId;
    private Long userId;
    private Long postId;
    private Boolean favorited;
    private java.time.LocalDateTime timestamp;
}
