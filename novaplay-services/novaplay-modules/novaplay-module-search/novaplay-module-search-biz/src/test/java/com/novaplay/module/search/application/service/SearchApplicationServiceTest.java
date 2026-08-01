package com.novaplay.module.search.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.module.search.application.command.RecordSearchHistoryCommand;
import com.novaplay.module.search.domain.gateway.SearchCacheGateway;
import com.novaplay.module.search.domain.model.SearchHistoryFactory;
import com.novaplay.module.search.domain.repository.SearchHistoryRepository;
import com.novaplay.module.search.domain.service.HotKeywordDomainService;
import com.novaplay.module.search.domain.service.SearchHistoryDomainService;
import com.novaplay.module.search.domain.service.SearchTagDomainService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SearchApplicationServiceTest {
    @Mock private SearchHistoryRepository historyRepository;
    @Mock private SearchHistoryDomainService historyDomainService;
    @Mock private HotKeywordDomainService hotKeywordDomainService;
    @Mock private SearchTagDomainService searchTagDomainService;
    @Mock private SearchCacheGateway cacheGateway;
    @Mock private DomainEventPublisher eventPublisher;
    private SearchApplicationService service;

    @org.junit.jupiter.api.BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-08-01T00:00:00Z"), ZoneId.of("UTC"));
        service = new SearchApplicationService(historyRepository, historyDomainService, hotKeywordDomainService,
                searchTagDomainService, cacheGateway, eventPublisher, clock);
    }

    @Test
    @DisplayName("recordSearchHistory delegates to domain service")
    void record() {
        when(historyDomainService.recordOrUpdate(any(), any(), any(), any(), any()))
                .thenReturn(SearchHistoryFactory.create(1L, "kw",
                        com.novaplay.module.search.domain.enums.SearchType.GLOBAL, null, LocalDateTime.now()));
        RecordSearchHistoryCommand command = new RecordSearchHistoryCommand();
        command.setUserId(1L);
        command.setKeyword("kw");
        command.setSearchType("GLOBAL");
        service.recordSearchHistory(command);
        verify(hotKeywordDomainService).increment(any(), any(), eq(1L), any());
        verify(cacheGateway).evictHistory(1L);
    }
}
