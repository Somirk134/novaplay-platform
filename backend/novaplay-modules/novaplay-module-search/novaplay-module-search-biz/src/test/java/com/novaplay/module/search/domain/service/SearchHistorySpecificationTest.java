package com.novaplay.module.search.domain.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class SearchHistorySpecificationTest {
    @Test
    @DisplayName("ownership and limit rules")
    void rules() {
        assertThat(SearchHistorySpecification.isOwnedByUser(1L, 1L)).isTrue();
        assertThat(SearchHistorySpecification.isOwnedByUser(1L, 2L)).isFalse();
        assertThat(SearchHistorySpecification.exceedsLimit(49)).isFalse();
        assertThat(SearchHistorySpecification.exceedsLimit(50)).isTrue();
    }
}
