package com.novaplay.module.search.domain.service;

import com.novaplay.module.search.domain.enums.SearchType;
import com.novaplay.module.search.domain.model.SearchHistory;
import com.novaplay.module.search.domain.repository.SearchHistoryRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SearchHistoryDomainServiceTest {
    @Mock private SearchHistoryRepository repository;
    private SearchHistoryDomainService service;

    @org.junit.jupiter.api.BeforeEach
    void setUp() { service = new SearchHistoryDomainService(repository); }

    @Test
    @DisplayName("recordOrUpdate creates new history")
    void create() {
        when(repository.findByUserKeywordType(any(), any(), any())).thenReturn(Optional.empty());
        when(repository.countByUserId(1L)).thenReturn(0L);
        when(repository.save(any())).thenAnswer(inv -> { SearchHistory h = inv.getArgument(0); return h; });
        SearchHistory result = service.recordOrUpdate(1L, "test", SearchType.GLOBAL, "APP", LocalDateTime.now());
        assertThat(result.getKeyword().getValue()).isEqualTo("test");
        verify(repository).save(any());
    }
}
