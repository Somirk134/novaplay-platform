# API impls, controllers, config, tests, write logic

add_main("infrastructure/api/SearchApiImpl.java", f"""
package com.novaplay.module.search.infrastructure.api;

import com.novaplay.module.search.api.SearchApi;
import com.novaplay.module.search.api.dto.*;
import com.novaplay.module.search.application.service.SearchApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
{P}
@RequiredArgsConstructor
public class SearchApiImpl implements SearchApi {{
    private final SearchApplicationService applicationService;

    @Override public void recordSearchHistory(RecordSearchHistoryCommand command) {{
        applicationService.recordSearchHistory(command.getUserId(), command.getKeyword(), command.getSearchType());
    }}
    @Override public void clearSearchHistory(ClearSearchHistoryCommand command) {{
        applicationService.clearSearchHistory(command.getUserId());
    }}
    @Override public void deleteSearchHistory(DeleteSearchHistoryCommand command) {{
        applicationService.deleteSearchHistory(command.getUserId(), command.getHistoryId());
    }}
    @Override public void incrementHotKeyword(IncrementHotKeywordCommand command) {{
        applicationService.incrementHotKeyword(command.getKeyword(), "GLOBAL", command.getDelta() == null ? 1 : command.getDelta());
    }}
    @Override public Long upsertSearchTag(UpsertSearchTagCommand command) {{
        return applicationService.upsertSearchTag(command.getTagCode(), command.getTagName(), command.getStatus());
    }}
    @Override public void bindSearchTag(BindSearchTagCommand command) {{
        applicationService.bindSearchTag(command.getTagId(), command.getTargetType(), command.getTargetId());
    }}
}}
""")

add_main("infrastructure/api/SearchQueryApiImpl.java", f"""
package com.novaplay.module.search.infrastructure.api;

import com.novaplay.module.search.api.SearchQueryApi;
import com.novaplay.module.search.api.dto.*;
import com.novaplay.module.search.application.service.SearchQueryApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
{P}
@RequiredArgsConstructor
public class SearchQueryApiImpl implements SearchQueryApi {{
    private final SearchQueryApplicationService queryService;

    @Override public SearchResultDTO globalSearch(GlobalSearchQuery query) {{ return queryService.globalSearch(query); }}
    @Override public SearchResultDTO gameSearch(GameSearchQuery query) {{ return queryService.gameSearch(query); }}
    @Override public SearchResultDTO companionSearch(CompanionSearchQuery query) {{ return queryService.companionSearch(query); }}
    @Override public SearchResultDTO serviceSearch(ServiceSearchQuery query) {{ return queryService.serviceSearch(query); }}
    @Override public SearchResultDTO studioSearch(StudioSearchQuery query) {{ return queryService.studioSearch(query); }}
    @Override public SearchResultDTO reviewSearch(ReviewSearchQuery query) {{ return queryService.reviewSearch(query); }}
    @Override public List<SearchSuggestionDTO> suggest(SuggestQuery query) {{ return queryService.suggest(query); }}
    @Override public List<HotKeywordDTO> hotKeywords(HotKeywordQuery query) {{ return queryService.hotKeywords(query); }}
    @Override public List<SearchHistoryDTO> searchHistory(SearchHistoryQuery query) {{ return queryService.searchHistory(query); }}
}}
""")

add_main("infrastructure/api/SearchStatisticsApiImpl.java", f"""
package com.novaplay.module.search.infrastructure.api;

import com.novaplay.module.search.api.SearchStatisticsApi;
import com.novaplay.module.search.api.dto.*;
import com.novaplay.module.search.application.service.SearchStatisticsApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
{P}
@RequiredArgsConstructor
public class SearchStatisticsApiImpl implements SearchStatisticsApi {{
    private final SearchStatisticsApplicationService statisticsService;

    @Override public KeywordStatisticsDTO getKeywordStatistics(GetKeywordStatisticsQuery query) {{
        return statisticsService.getKeywordStatistics(query);
    }}
    @Override public SearchOverviewDTO getSearchOverview(GetSearchOverviewQuery query) {{
        return statisticsService.getSearchOverview(query);
    }}
    @Override public List<HotKeywordDTO> getHotKeywordRank(GetHotKeywordRankQuery query) {{
        return statisticsService.getHotKeywordRank(query);
    }}
}}
""")

add_main("interfaces/web/SearchController.java", f"""
package com.novaplay.module.search.interfaces.web;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.search.api.SearchApi;
import com.novaplay.module.search.api.SearchQueryApi;
import com.novaplay.module.search.api.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/search")
{P}
@RequiredArgsConstructor
public class SearchController {{
    private final SearchApi searchApi;
    private final SearchQueryApi searchQueryApi;

    @GetMapping("/global")
    public Result<SearchResultDTO> global(GlobalSearchQuery query) {{
        return Result.success(searchQueryApi.globalSearch(query));
    }}

    @GetMapping("/game")
    public Result<SearchResultDTO> game(GameSearchQuery query) {{
        return Result.success(searchQueryApi.gameSearch(query));
    }}

    @GetMapping("/companion")
    public Result<SearchResultDTO> companion(CompanionSearchQuery query) {{
        return Result.success(searchQueryApi.companionSearch(query));
    }}

    @GetMapping("/service")
    public Result<SearchResultDTO> service(ServiceSearchQuery query) {{
        return Result.success(searchQueryApi.serviceSearch(query));
    }}

    @GetMapping("/studio")
    public Result<SearchResultDTO> studio(StudioSearchQuery query) {{
        return Result.success(searchQueryApi.studioSearch(query));
    }}

    @GetMapping("/review")
    public Result<SearchResultDTO> review(ReviewSearchQuery query) {{
        return Result.success(searchQueryApi.reviewSearch(query));
    }}

    @GetMapping("/suggest")
    public Result<List<SearchSuggestionDTO>> suggest(SuggestQuery query) {{
        return Result.success(searchQueryApi.suggest(query));
    }}

    @GetMapping("/hot")
    public Result<List<HotKeywordDTO>> hot(HotKeywordQuery query) {{
        return Result.success(searchQueryApi.hotKeywords(query));
    }}

    @GetMapping("/history")
    public Result<List<SearchHistoryDTO>> history(SearchHistoryQuery query) {{
        return Result.success(searchQueryApi.searchHistory(query));
    }}

    @DeleteMapping("/history")
    public Result<Void> clearHistory(@RequestParam Long userId) {{
        ClearSearchHistoryCommand cmd = new ClearSearchHistoryCommand();
        cmd.setUserId(userId);
        searchApi.clearSearchHistory(cmd);
        return Result.success();
    }}

    @DeleteMapping("/history/{{historyId}}")
    public Result<Void> deleteHistory(@PathVariable Long historyId, @RequestParam Long userId) {{
        DeleteSearchHistoryCommand cmd = new DeleteSearchHistoryCommand();
        cmd.setUserId(userId);
        cmd.setHistoryId(historyId);
        searchApi.deleteSearchHistory(cmd);
        return Result.success();
    }}
}}
""")

add_main("interfaces/admin/SearchAdminController.java", f"""
package com.novaplay.module.search.interfaces.admin;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.search.api.dto.HotKeywordDTO;
import com.novaplay.module.search.api.dto.UpsertSearchTagCommand;
import com.novaplay.module.search.application.service.SearchAdminApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/search")
{P}
@RequiredArgsConstructor
public class SearchAdminController {{
    private final SearchAdminApplicationService adminService;

    @GetMapping("/hot")
    public Result<List<HotKeywordDTO>> hot(@RequestParam(defaultValue = "GLOBAL") String searchType,
                                           @RequestParam(defaultValue = "20") int limit) {{
        return Result.success(adminService.listHotKeywords(searchType, limit));
    }}

    @PostMapping("/hot/{{id}}/pin")
    public Result<Void> pin(@PathVariable Long id) {{
        adminService.pinHotKeyword(id);
        return Result.success();
    }}

    @PostMapping("/hot/{{id}}/disable")
    public Result<Void> disable(@PathVariable Long id) {{
        adminService.disableHotKeyword(id);
        return Result.success();
    }}

    @PostMapping("/tags")
    public Result<Long> upsertTag(@RequestBody UpsertSearchTagCommand command) {{
        return Result.success(adminService.upsertTag(command.getTagCode(), command.getTagName(), command.getStatus()));
    }}
}}
""")

add_main("config/SearchModuleConfiguration.java", """
package com.novaplay.module.search.config;

import com.novaplay.common.constant.MqConstants;
import com.novaplay.framework.mq.support.QueueFactory;
import com.novaplay.module.companion.api.event.CompanionEventTopics;
import com.novaplay.module.game.api.event.GameEventTopics;
import com.novaplay.module.governance.api.event.ReviewEventTopics;
import com.novaplay.module.search.domain.repository.*;
import com.novaplay.module.search.domain.service.*;
import com.novaplay.module.search.infrastructure.mq.SearchIndexConsumer;
import com.novaplay.module.search.infrastructure.support.SearchMqConstants;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.EnableScheduling;
import java.time.Clock;

@Configuration
@ComponentScan(basePackages = "com.novaplay.module.search")
@EnableScheduling
public class SearchModuleConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public Clock searchClock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    @Profile("!standalone")
    @ConditionalOnBean(SearchHistoryRepository.class)
    public SearchHistoryDomainService searchHistoryDomainService(SearchHistoryRepository repository) {
        return new SearchHistoryDomainService(repository);
    }

    @Bean
    @Profile("!standalone")
    @ConditionalOnBean(HotKeywordRepository.class)
    public HotKeywordDomainService hotKeywordDomainService(HotKeywordRepository repository) {
        return new HotKeywordDomainService(repository);
    }

    @Bean
    @Profile("!standalone")
    @ConditionalOnBean(SearchTagRepository.class)
    public SearchTagDomainService searchTagDomainService(SearchTagRepository repository) {
        return new SearchTagDomainService(repository);
    }

    @Bean
    @Profile("!standalone")
    public SearchDomainService searchDomainService(com.novaplay.module.search.domain.gateway.SearchGateway gateway) {
        return new SearchDomainService(gateway);
    }

    @Bean
    @Profile("!standalone")
    public SuggestDomainService suggestDomainService(com.novaplay.module.search.domain.gateway.SearchGateway gateway) {
        return new SuggestDomainService(gateway);
    }

    @Configuration
    @Profile("!standalone")
    @ConditionalOnClass(SimpleMessageListenerContainer.class)
    @ConditionalOnBean(ConnectionFactory.class)
    @ConditionalOnProperty(prefix = "spring.rabbitmq", name = "host")
    static class SearchMqConfiguration {

        private Binding bind(Queue queue, String routingKey) {
            TopicExchange exchange = new TopicExchange(MqConstants.DOMAIN_EVENTS_EXCHANGE, true, false);
            return BindingBuilder.bind(queue).to(exchange).with(routingKey);
        }

        @Bean
        public Queue searchIndexQueue() {
            return QueueFactory.durableWithDlx(SearchIndexConsumer.QUEUE);
        }

        @Bean public Binding searchGameCreatedBinding(Queue searchIndexQueue) { return bind(searchIndexQueue, GameEventTopics.GAME_CREATED); }
        @Bean public Binding searchGameUpdatedBinding(Queue searchIndexQueue) { return bind(searchIndexQueue, GameEventTopics.GAME_UPDATED); }
        @Bean public Binding searchGameDisabledBinding(Queue searchIndexQueue) { return bind(searchIndexQueue, GameEventTopics.GAME_DISABLED); }
        @Bean public Binding searchCompanionCertifiedBinding(Queue searchIndexQueue) { return bind(searchIndexQueue, CompanionEventTopics.CERTIFIED); }
        @Bean public Binding searchCompanionBannedBinding(Queue searchIndexQueue) { return bind(searchIndexQueue, CompanionEventTopics.BANNED); }
        @Bean public Binding searchServiceChangedBinding(Queue searchIndexQueue) { return bind(searchIndexQueue, CompanionEventTopics.SERVICE_CHANGED); }
        @Bean public Binding searchServicePublishedBinding(Queue searchIndexQueue) { return bind(searchIndexQueue, CompanionEventTopics.SERVICE_PUBLISHED); }
        @Bean public Binding searchServiceUnpublishedBinding(Queue searchIndexQueue) { return bind(searchIndexQueue, CompanionEventTopics.SERVICE_UNPUBLISHED); }
        @Bean public Binding searchReviewApprovedBinding(Queue searchIndexQueue) { return bind(searchIndexQueue, ReviewEventTopics.APPROVED); }
        @Bean public Binding searchReviewDeletedBinding(Queue searchIndexQueue) { return bind(searchIndexQueue, ReviewEventTopics.DELETED); }
        @Bean public Binding searchReviewUpdatedBinding(Queue searchIndexQueue) { return bind(searchIndexQueue, ReviewEventTopics.UPDATED); }

        @Bean
        public SimpleMessageListenerContainer searchIndexListener(ConnectionFactory connectionFactory,
                                                                  SearchIndexConsumer consumer) {
            SimpleMessageListenerContainer container = new SimpleMessageListenerContainer(connectionFactory);
            container.setQueueNames(SearchIndexConsumer.QUEUE);
            container.setMessageListener(consumer);
            return container;
        }
    }
}
""")

# ==================== TESTS ====================
add_test("domain/model/SearchHistoryTest.java", """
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
""")

add_test("domain/model/HotKeywordTest.java", """
package com.novaplay.module.search.domain.model;

import com.novaplay.module.search.domain.enums.SearchType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.assertj.core.api.Assertions.assertThat;

class HotKeywordTest {
    @Test
    @DisplayName("incrementSearch updates score")
    void increment() {
        HotKeyword kw = HotKeywordFactory.createAuto("hello", SearchType.GLOBAL, LocalDateTime.now());
        kw.incrementSearch(3, LocalDateTime.now());
        assertThat(kw.getHotScore().getSearchCount()).isEqualTo(3);
        assertThat(kw.isEnabled()).isTrue();
    }
}
""")

add_test("domain/model/SearchTagTest.java", """
package com.novaplay.module.search.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.search.domain.enums.SearchTagSource;
import com.novaplay.module.search.domain.enums.TargetType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SearchTagTest {
    @Test
    @DisplayName("bind creates relation")
    void bind() {
        SearchTag tag = SearchTagFactory.create("SKILL", "技术流");
        tag.bind(TargetType.COMPANION, 100L, SearchTagSource.MANUAL);
        assertThat(tag.getRelations()).hasSize(1);
    }

    @Test
    @DisplayName("duplicate bind throws")
    void duplicateBind() {
        SearchTag tag = SearchTagFactory.create("SKILL", "技术流");
        tag.bind(TargetType.COMPANION, 100L, SearchTagSource.MANUAL);
        assertThrows(BusinessException.class, () -> tag.bind(TargetType.COMPANION, 100L, SearchTagSource.MANUAL));
    }
}
""")

add_test("domain/service/SearchHistoryDomainServiceTest.java", """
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
""")

add_test("application/service/SearchApplicationServiceTest.java", """
package com.novaplay.module.search.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.module.search.domain.gateway.SearchCacheGateway;
import com.novaplay.module.search.domain.model.SearchHistory;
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
                .thenReturn(SearchHistoryFactory.create(1L, "kw", com.novaplay.module.search.domain.enums.SearchType.GLOBAL, null, LocalDateTime.now()));
        service.recordSearchHistory(1L, "kw", "GLOBAL");
        verify(hotKeywordDomainService).increment(any(), any(), eq(1L), any());
        verify(cacheGateway).evictHistory(1L);
    }
}
""")

add_test("application/service/SearchQueryApplicationServiceTest.java", """
package com.novaplay.module.search.application.service;

import com.novaplay.module.search.api.dto.GlobalSearchQuery;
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
""")

add_test("infrastructure/persistence/repository/SearchHistoryRepositoryImplTest.java", """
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
""")

add_test("interfaces/web/SearchControllerTest.java", """
package com.novaplay.module.search.interfaces.web;

import com.novaplay.module.search.api.SearchApi;
import com.novaplay.module.search.api.SearchQueryApi;
import com.novaplay.module.search.api.dto.SearchResultDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class SearchControllerTest {
    @Mock private SearchApi searchApi;
    @Mock private SearchQueryApi searchQueryApi;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new SearchController(searchApi, searchQueryApi)).build();
    }

    @Test
    @DisplayName("GET /api/v1/search/global returns result")
    void global() throws Exception {
        SearchResultDTO dto = new SearchResultDTO();
        dto.setTotal(5L);
        when(searchQueryApi.globalSearch(any())).thenReturn(dto);
        mockMvc.perform(get("/api/v1/search/global").param("keyword", "test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.total").value(5));
    }
}
""")

add_test("interfaces/admin/SearchAdminControllerTest.java", """
package com.novaplay.module.search.interfaces.admin;

import com.novaplay.module.search.application.service.SearchAdminApplicationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.util.List;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockioExtension.class)
class SearchAdminControllerTest {
    @Mock private SearchAdminApplicationService adminService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new SearchAdminController(adminService)).build();
    }

    @Test
    @DisplayName("GET /api/v1/admin/search/hot returns list")
    void hot() throws Exception {
        when(adminService.listHotKeywords(anyString(), anyInt())).thenReturn(List.of());
        mockMvc.perform(get("/api/v1/admin/search/hot"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
    }
}
""")

# Fix typo in test
test_files["interfaces/admin/SearchAdminControllerTest.java"] = test_files["interfaces/admin/SearchAdminControllerTest.java"].replace("MockioExtension", "MockitoExtension")

# ==================== WRITE FILES ====================
POM_CONTENT = '''<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>com.novaplay</groupId>
        <artifactId>novaplay-module-search</artifactId>
        <version>${revision}</version>
    </parent>
    <artifactId>novaplay-module-search-biz</artifactId>
    <name>NovaPlay Module search BIZ</name>
    <dependencies>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-module-search-api</artifactId>
            <version>${revision}</version>
        </dependency>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-module-companion-api</artifactId>
            <version>${revision}</version>
        </dependency>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-module-game-api</artifactId>
            <version>${revision}</version>
        </dependency>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-module-governance-api</artifactId>
            <version>${revision}</version>
        </dependency>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-common</artifactId>
        </dependency>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-framework-web</artifactId>
        </dependency>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-framework-security</artifactId>
        </dependency>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-framework-mybatis</artifactId>
        </dependency>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-framework-redis</artifactId>
        </dependency>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-framework-mq</artifactId>
        </dependency>
        <dependency>
            <groupId>com.novaplay</groupId>
            <artifactId>novaplay-framework-es</artifactId>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <scope>provided</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>
</project>
'''

def write_all():
    written = []
    for rel, content in main_files.items():
        path = MAIN / rel
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(content, encoding="utf-8", newline="\n")
        written.append(str(path))
    for rel, content in test_files.items():
        path = TEST / rel
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(content, encoding="utf-8", newline="\n")
        written.append(str(path))
    POM.write_text(POM_CONTENT, encoding="utf-8", newline="\n")
    written.append(str(POM))
    return written

written_files = write_all()
print(f"Generated {len(main_files)} main + {len(test_files)} test Java files")
print(f"Updated pom.xml")
for f in sorted(written_files):
    print(f"  {f}")
