package com.novaplay.module.search.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.search.domain.enums.HotKeywordSource;
import com.novaplay.module.search.domain.enums.SearchErrorCode;
import com.novaplay.module.search.domain.enums.SearchType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class HotKeyword {
    private Long id;
    private Keyword keyword;
    private SearchType searchType;
    private HotScore hotScore;
    private Integer rankNo;
    private HotKeywordSource source;
    private boolean pinned;
    private String status;
    private LocalDateTime lastSearchedAt;

    public static HotKeyword createAuto(Keyword keyword, SearchType searchType, LocalDateTime now) {
        return HotKeyword.builder()
                .keyword(keyword)
                .searchType(searchType)
                .hotScore(HotScore.builder().score(0).searchCount(0).clickCount(0)
                        .ctr(java.math.BigDecimal.ZERO).build())
                .source(HotKeywordSource.AUTO)
                .pinned(false)
                .status("ENABLED")
                .lastSearchedAt(now)
                .build();
    }

    public void incrementSearch(long delta, LocalDateTime now) {
        hotScore.incrementSearch(delta);
        lastSearchedAt = now;
    }

    public void pin() {
        pinned = true;
        source = HotKeywordSource.MANUAL;
    }

    public void disable() {
        if ("DISABLED".equals(status)) {
            throw new BusinessException(SearchErrorCode.INVALID_HOT_KEYWORD_STATUS);
        }
        status = "DISABLED";
    }

    public void enable() {
        status = "ENABLED";
    }

    public boolean isEnabled() {
        return "ENABLED".equals(status);
    }
}
