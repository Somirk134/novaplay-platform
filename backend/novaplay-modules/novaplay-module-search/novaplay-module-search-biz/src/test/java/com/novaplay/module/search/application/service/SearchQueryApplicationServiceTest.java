package com.novaplay.module.search.application.service;

import com.novaplay.module.search.application.query.GlobalSearchQuery;
import com.novaplay.module.search.domain.gateway.SearchCacheGateway;
import com.novaplay.module.search.domain.model.SearchResult;
import com.novaplay.module.search.domain.repository.HotKeywordRepository;
import com.novaplay.module.search.domain.repository.SearchHistoryRepository;
import com.novaplay.module.search.domain.service.SearchDomainService;
import com.novaplay.module.search.domain.service.SuggestDomainService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SearchQueryApplicationServiceTest {
    @Mock private SearchDomainService searchDomainService;
    @Mock private SuggestDomainService suggestDomainService;
    @Mock private SearchHistoryRepository historyRepository;
    @Mock private HotKeywordRepository hotKeywordRepository;
    @Mock private SearchCacheGateway cacheGateway;
    private SearchQueryApplicationService service;

    @org.junit.jupiter.api.BeforeEach
    void setUp() {
        service = new SearchQueryApplicationService(searchDomainService, suggestDomainService,
                historyRepository, hotKeywordRepository, cacheGateway);
    }

    @Test
    @DisplayName("globalSearch returns result")
    void globalSearch() {
        when(cacheGateway.getSearchCache(any())).thenReturn(Optional.empty());
        when(searchDomainService.execute(any())).thenReturn(SearchResult.builder().total(1).page(1).size(20).build());
        GlobalSearchQuery query = new GlobalSearchQuery();
        query.setKeyword("test");
        assertThat(service.globalSearch(query).getTotal()).isEqualTo(1);
    }
}
