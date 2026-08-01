package com.novaplay.module.search.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class SearchHistoryDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private Long historyId;
    private String keyword;
    private String searchType;
    private Integer searchCount;
    private LocalDateTime lastSearchedAt;
}
