package com.novaplay.module.search.api.event;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class SuggestUpdatedEventDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String eventId;
    private String prefix;
    private Integer count;
    private LocalDateTime timestamp;
}
