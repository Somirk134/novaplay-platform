package com.novaplay.module.search.domain.model;

import com.novaplay.module.search.domain.enums.SearchTagSource;

public final class SearchTagFactory {
    private SearchTagFactory() {}

    public static SearchTag create(String tagCode, String tagName) {
        return SearchTag.create(tagCode, tagName, SearchTagSource.MANUAL);
    }
}
