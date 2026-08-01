package com.novaplay.module.search.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.search.application.command.*;
import com.novaplay.module.search.domain.enums.*;
import com.novaplay.module.search.domain.event.SearchStatisticsChangedEvent;
import com.novaplay.module.search.domain.gateway.SearchCacheGateway;
import com.novaplay.module.search.domain.model.SearchHistory;
import com.novaplay.module.search.domain.repository.SearchHistoryRepository;
import com.novaplay.module.search.domain.service.HotKeywordDomainService;
import com.novaplay.module.search.domain.service.SearchHistoryDomainService;
import com.novaplay.module.search.domain.service.SearchTagDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.time.LocalDateTime;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class SearchApplicationService {
    private final SearchHistoryRepository historyRepository;
    private final SearchHistoryDomainService historyDomainService;
    private final HotKeywordDomainService hotKeywordDomainService;
    private final SearchTagDomainService searchTagDomainService;
    private final SearchCacheGateway cacheGateway;
    private final DomainEventPublisher eventPublisher;
    private final Clock clock;

    @Transactional(rollbackFor = Exception.class)
    public void recordSearchHistory(RecordSearchHistoryCommand command) {
        SearchType type = SearchType.from(command.getSearchType());
        LocalDateTime now = LocalDateTime.now(clock);
        historyDomainService.recordOrUpdate(command.getUserId(), command.getKeyword(), type,
                command.getClientType(), now);
        hotKeywordDomainService.increment(command.getKeyword(), type, 1, now);
        cacheGateway.evictHistory(command.getUserId());
        cacheGateway.evictHot();
        eventPublisher.publish(new SearchStatisticsChangedEvent("keyword", command.getKeyword(), 1, 0));
    }

    @Transactional(rollbackFor = Exception.class)
    public void clearSearchHistory(ClearSearchHistoryCommand command) {
        historyRepository.deleteAllByUserId(command.getUserId());
        cacheGateway.evictHistory(command.getUserId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteSearchHistory(DeleteSearchHistoryCommand command) {
        SearchHistory history = historyRepository.findById(command.getHistoryId())
                .orElseThrow(() -> new BusinessException(SearchErrorCode.SEARCH_HISTORY_NOT_FOUND));
        historyDomainService.assertOwned(history, command.getUserId());
        history.markDeleted();
        historyRepository.deleteById(command.getHistoryId());
        cacheGateway.evictHistory(command.getUserId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void incrementHotKeyword(IncrementHotKeywordCommand command) {
        String searchType = command.getSearchType() == null ? "GLOBAL" : command.getSearchType();
        long delta = command.getDelta() == null ? 1L : command.getDelta();
        hotKeywordDomainService.increment(command.getKeyword(), SearchType.from(searchType), delta,
                LocalDateTime.now(clock));
        cacheGateway.evictHot();
    }

    @Transactional(rollbackFor = Exception.class)
    public Long upsertSearchTag(UpsertSearchTagCommand command) {
        SearchTagStatus tagStatus = command.getStatus() == null
                ? SearchTagStatus.ENABLED : SearchTagStatus.valueOf(command.getStatus());
        return searchTagDomainService.upsert(command.getTagCode(), command.getTagName(), tagStatus).getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void bindSearchTag(BindSearchTagCommand command) {
        searchTagDomainService.bind(command.getTagId(), TargetType.from(command.getTargetType()),
                command.getTargetId(), SearchTagSource.MANUAL);
    }
}
