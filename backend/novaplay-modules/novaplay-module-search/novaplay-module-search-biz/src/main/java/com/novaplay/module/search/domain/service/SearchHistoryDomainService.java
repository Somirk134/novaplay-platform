package com.novaplay.module.search.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.search.domain.enums.SearchErrorCode;
import com.novaplay.module.search.domain.enums.SearchType;
import com.novaplay.module.search.domain.model.SearchHistory;
import com.novaplay.module.search.domain.model.SearchHistoryFactory;
import com.novaplay.module.search.domain.repository.SearchHistoryRepository;
import java.time.LocalDateTime;
import java.util.List;

public class SearchHistoryDomainService {
    private final SearchHistoryRepository historyRepository;

    public SearchHistoryDomainService(SearchHistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
    }

    public SearchHistory recordOrUpdate(Long userId, String keyword, SearchType searchType,
                                        String clientType, LocalDateTime now) {
        String normalized = keyword.trim().toLowerCase();
        return historyRepository.findByUserKeywordType(userId, normalized, searchType)
                .map(existing -> {
                    existing.recordAgain(now);
                    historyRepository.update(existing);
                    return existing;
                })
                .orElseGet(() -> {
                    if (SearchHistorySpecification.exceedsLimit(historyRepository.countByUserId(userId))) {
                        trimOldest(userId);
                    }
                    SearchHistory created = SearchHistoryFactory.create(userId, keyword, searchType, clientType, now);
                    return historyRepository.save(created);
                });
    }

    public void assertOwned(SearchHistory history, Long userId) {
        if (!SearchHistorySpecification.isOwnedByUser(history.getUserId(), userId)) {
            throw new BusinessException(SearchErrorCode.PERMISSION_DENIED);
        }
    }

    private void trimOldest(Long userId) {
        List<SearchHistory> histories = historyRepository.findByUserId(userId, SearchHistorySpecification.MAX_HISTORY_COUNT);
        if (!histories.isEmpty()) {
            historyRepository.deleteById(histories.get(histories.size() - 1).getId());
        }
    }
}
