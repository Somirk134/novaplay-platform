package com.novaplay.module.search.infrastructure.persistence.repository;

import com.novaplay.module.search.domain.enums.SearchType;
import com.novaplay.module.search.domain.model.SearchHistory;
import com.novaplay.module.search.domain.model.SearchHistoryFactory;
import com.novaplay.module.search.infrastructure.persistence.dataobject.SearchHistoryDO;
import com.novaplay.module.search.infrastructure.persistence.mapper.SearchHistoryMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SearchHistoryRepositoryImplTest {
    @Mock private SearchHistoryMapper mapper;
    private SearchHistoryRepositoryImpl repository;

    @org.junit.jupiter.api.BeforeEach
    void setUp() { repository = new SearchHistoryRepositoryImpl(mapper); }

    @Test
    @DisplayName("save inserts history")
    void save() {
        SearchHistoryDO row = new SearchHistoryDO();
        row.setId(1L);
        row.setUserId(100L);
        row.setKeyword("test");
        row.setKeywordNormalized("test");
        row.setSearchType("GLOBAL");
        row.setSearchCount(1);
        when(mapper.selectById(any())).thenReturn(row);
        SearchHistory history = SearchHistoryFactory.create(100L, "test", SearchType.GLOBAL, "APP", LocalDateTime.now());
        repository.save(history);
        ArgumentCaptor<SearchHistoryDO> captor = ArgumentCaptor.forClass(SearchHistoryDO.class);
        verify(mapper).insert(captor.capture());
        assertThat(captor.getValue().getUserId()).isEqualTo(100L);
    }
}
