package com.novaplay.module.search.domain.repository;

import com.novaplay.module.search.domain.enums.SearchType;
import com.novaplay.module.search.domain.model.HotKeyword;
import java.util.List;
import java.util.Optional;

public interface HotKeywordRepository {
    Optional<HotKeyword> findById(Long id);
    Optional<HotKeyword> findByNormalizedKeyword(String keywordNormalized, SearchType searchType);
    List<HotKeyword> findTopByType(SearchType searchType, int limit);
    HotKeyword save(HotKeyword keyword);
    void update(HotKeyword keyword);
}
