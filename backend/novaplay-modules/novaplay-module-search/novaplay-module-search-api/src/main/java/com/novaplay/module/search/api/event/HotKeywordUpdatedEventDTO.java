package com.novaplay.module.search.api.event;

import com.novaplay.module.search.api.dto.HotKeywordDTO;
import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class HotKeywordUpdatedEventDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private String eventId;
    private List<HotKeywordDTO> topKeywords;
    private LocalDateTime timestamp;
}
