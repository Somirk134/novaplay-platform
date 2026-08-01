package com.novaplay.module.search.domain.model;

import com.novaplay.module.search.domain.enums.SearchType;

public final class HotKeywordFactory {
    private HotKeywordFactory() {}

    public static HotKeyword createAuto(String keyword, SearchType searchType, java.time.LocalDateTime now) {
        return HotKeyword.createAuto(Keyword.of(keyword), searchType, now);
    }
}
