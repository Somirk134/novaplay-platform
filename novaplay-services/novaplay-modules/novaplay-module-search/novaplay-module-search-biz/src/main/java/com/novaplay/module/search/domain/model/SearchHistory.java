package com.novaplay.module.search.domain.model;

import com.novaplay.common.exception.BusinessException;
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
public class SearchHistory {
    private Long id;
    private Long userId;
    private Keyword keyword;
    private SearchType searchType;
    private int searchCount;
    private LocalDateTime lastSearchedAt;
    private String clientType;
    private String extJson;
    private boolean deleted;

    public static SearchHistory create(Long userId, Keyword keyword, SearchType searchType,
                                       String clientType, LocalDateTime now) {
        return SearchHistory.builder()
                .userId(userId)
                .keyword(keyword)
                .searchType(searchType)
                .searchCount(1)
                .lastSearchedAt(now)
                .clientType(clientType)
                .deleted(false)
                .build();
    }

    public void recordAgain(LocalDateTime now) {
        searchCount++;
        lastSearchedAt = now;
    }

    public void markDeleted() {
        if (deleted) {
            throw new BusinessException(SearchErrorCode.SEARCH_HISTORY_NOT_FOUND);
        }
        deleted = true;
    }
}
