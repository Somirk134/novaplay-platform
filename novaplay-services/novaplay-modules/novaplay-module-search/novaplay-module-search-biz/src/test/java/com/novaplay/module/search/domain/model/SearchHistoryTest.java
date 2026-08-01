package com.novaplay.module.search.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.search.domain.enums.SearchType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SearchHistoryTest {
    @Test
    @DisplayName("recordAgain increments count")
    void recordAgain() {
        SearchHistory h = SearchHistoryFactory.create(1L, "test", SearchType.GLOBAL, "APP", LocalDateTime.now());
        h.recordAgain(LocalDateTime.now());
        assertThat(h.getSearchCount()).isEqualTo(2);
    }

    @Test
    @DisplayName("markDeleted throws when already deleted")
    void markDeletedTwice() {
        SearchHistory h = SearchHistoryFactory.create(1L, "test", SearchType.GLOBAL, null, LocalDateTime.now());
        h.markDeleted();
        assertThrows(BusinessException.class, h::markDeleted);
    }
}
