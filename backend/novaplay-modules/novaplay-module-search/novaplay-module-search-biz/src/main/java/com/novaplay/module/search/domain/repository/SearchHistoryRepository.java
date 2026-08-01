package com.novaplay.module.search.domain.repository;

import com.novaplay.module.search.domain.enums.SearchType;
import com.novaplay.module.search.domain.model.SearchHistory;
import java.util.List;
import java.util.Optional;

public interface SearchHistoryRepository {
    Optional<SearchHistory> findById(Long id);
    Optional<SearchHistory> findByUserKeywordType(Long userId, String keywordNormalized, SearchType searchType);
    List<SearchHistory> findByUserId(Long userId, int limit);
    SearchHistory save(SearchHistory history);
    void update(SearchHistory history);
    void deleteById(Long id);
    void deleteAllByUserId(Long userId);
    long countByUserId(Long userId);
}
