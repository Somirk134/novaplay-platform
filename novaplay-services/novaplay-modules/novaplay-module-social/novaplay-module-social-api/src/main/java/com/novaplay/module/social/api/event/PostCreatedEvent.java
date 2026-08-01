package com.novaplay.module.social.api.event;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class PostCreatedEvent implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String eventId;
    private Long postId;
    private Long authorId;
    private String status;
    private java.time.LocalDateTime timestamp;
}
