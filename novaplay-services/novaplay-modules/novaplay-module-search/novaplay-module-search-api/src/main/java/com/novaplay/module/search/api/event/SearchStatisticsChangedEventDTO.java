package com.novaplay.module.search.api.event;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class SearchStatisticsChangedEventDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String eventId;
    private String dimension;
    private String keyword;
    private Long searchCount;
    private Long clickCount;
    private BigDecimal ctr;
    private LocalDateTime timestamp;
}
