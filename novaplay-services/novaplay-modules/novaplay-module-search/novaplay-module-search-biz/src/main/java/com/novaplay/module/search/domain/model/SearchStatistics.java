package com.novaplay.module.search.domain.model;

import lombok.Builder;
import lombok.Getter;
import java.math.BigDecimal;

@Getter
@Builder
public class SearchStatistics {
    private String dimension;
    private String key;
    private long searchCount;
    private long clickCount;
    private BigDecimal ctr;
}
