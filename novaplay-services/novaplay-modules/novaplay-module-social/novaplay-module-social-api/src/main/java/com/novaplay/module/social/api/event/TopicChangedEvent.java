package com.novaplay.module.social.api.event;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class TopicChangedEvent implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String eventId;
    private Long topicId;
    private String status;
    private Boolean hotFlag;
    private java.time.LocalDateTime timestamp;
}
