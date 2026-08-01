package com.novaplay.module.social.api.event;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class CommentCreatedEvent implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String eventId;
    private Long commentId;
    private Long postId;
    private Long userId;
    private java.time.LocalDateTime timestamp;
}
