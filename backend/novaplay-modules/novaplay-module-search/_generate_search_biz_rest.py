# Continuation of generate_search_biz.py - merged at runtime

# ==================== DOMAIN REPOSITORIES ====================
add_main("domain/repository/SearchHistoryRepository.java", """
package com.novaplay.module.search.domain.repository;

import com.novaplay.module.search.domain.enums.SearchType;
import com.novaplay.module.search.domain.model.SearchHistory;
import java.util.List;
import java.util.Optional;

public interface SearchHistoryRepository {
    Optional<SearchHistory> findById(Long id);
    Optional<SearchHistory> findByUserKeywordType(Long userId, String keywordNormalized, SearchType searchType);
    List<SearchHistory> findByUserId(Long userId, int limit);
    SearchHistory save(SearchHistory history);
    void update(SearchHistory history);
    void deleteById(Long id);
    void deleteAllByUserId(Long userId);
    long countByUserId(Long userId);
}
""")

add_main("domain/repository/HotKeywordRepository.java", """
package com.novaplay.module.search.domain.repository;

import com.novaplay.module.search.domain.enums.SearchType;
import com.novaplay.module.search.domain.model.HotKeyword;
import java.util.List;
import java.util.Optional;

public interface HotKeywordRepository {
    Optional<HotKeyword> findById(Long id);
    Optional<HotKeyword> findByNormalizedKeyword(String keywordNormalized, SearchType searchType);
    List<HotKeyword> findTopByType(SearchType searchType, int limit);
    HotKeyword save(HotKeyword keyword);
    void update(HotKeyword keyword);
}
""")

add_main("domain/repository/SearchTagRepository.java", """
package com.novaplay.module.search.domain.repository;

import com.novaplay.module.search.domain.model.SearchTag;
import java.util.List;
import java.util.Optional;

public interface SearchTagRepository {
    Optional<SearchTag> findById(Long id);
    Optional<SearchTag> findByCode(String tagCode);
    List<SearchTag> findEnabled();
    SearchTag save(SearchTag tag);
    void update(SearchTag tag);
}
""")

add_main("domain/repository/SearchOutboxRepository.java", """
package com.novaplay.module.search.domain.repository;

import com.novaplay.module.search.domain.model.SearchOutboxEvent;
import java.time.LocalDateTime;
import java.util.List;

public interface SearchOutboxRepository {
    SearchOutboxEvent save(SearchOutboxEvent event);
    void update(SearchOutboxEvent event);
    List<SearchOutboxEvent> findPending(LocalDateTime before, int limit);
}
""")

# ==================== DOMAIN GATEWAYS ====================
add_main("domain/gateway/SearchGateway.java", """
package com.novaplay.module.search.domain.gateway;

import com.novaplay.module.search.domain.model.SearchCondition;
import com.novaplay.module.search.domain.model.SearchResult;
import com.novaplay.module.search.domain.model.SearchSuggestion;
import java.util.List;

public interface SearchGateway {
    SearchResult search(SearchCondition condition);
    List<SearchSuggestion> suggest(String prefix, String searchType, int limit);
}
""")

add_main("domain/gateway/SearchCacheGateway.java", """
package com.novaplay.module.search.domain.gateway;

import com.novaplay.module.search.domain.model.HotKeyword;
import com.novaplay.module.search.domain.model.SearchHistory;
import com.novaplay.module.search.domain.model.SearchResult;
import com.novaplay.module.search.domain.model.SearchSuggestion;
import java.util.List;
import java.util.Optional;

public interface SearchCacheGateway {
    void evictHistory(Long userId);
    Optional<List<SearchHistory>> getHistory(Long userId);
    void putHistory(Long userId, List<SearchHistory> histories);
    void evictHot();
    Optional<List<HotKeyword>> getHot();
    void putHot(List<HotKeyword> keywords);
    void evictSuggest(String prefix);
    Optional<List<SearchSuggestion>> getSuggest(String prefix);
    void putSuggest(String prefix, List<SearchSuggestion> suggestions);
    void evictSearchCache(String queryHash);
    Optional<SearchResult> getSearchCache(String queryHash);
    void putSearchCache(String queryHash, SearchResult result);
}
""")

add_main("domain/gateway/StatisticsGateway.java", """
package com.novaplay.module.search.domain.gateway;

import com.novaplay.module.search.domain.model.SearchStatistics;
import java.util.Optional;

public interface StatisticsGateway {
    void put(SearchStatistics statistics);
    Optional<SearchStatistics> get(String dimension, String key);
    void evict(String dimension, String key);
}
""")

add_main("domain/gateway/CompanionIndexGateway.java", """
package com.novaplay.module.search.domain.gateway;

import java.util.Map;
import java.util.Optional;

public interface CompanionIndexGateway {
    Optional<Map<String, Object>> fetchCompanion(Long companionId);
    Optional<Map<String, Object>> fetchService(Long serviceId);
}
""")

# ==================== DOMAIN SERVICES ====================
add_main("domain/service/SearchHistorySpecification.java", """
package com.novaplay.module.search.domain.service;

public final class SearchHistorySpecification {
    public static final int MAX_HISTORY_COUNT = 50;

    private SearchHistorySpecification() {}

    public static boolean isOwnedByUser(Long historyUserId, Long operatorUserId) {
        return historyUserId != null && historyUserId.equals(operatorUserId);
    }

    public static boolean exceedsLimit(long currentCount) {
        return currentCount >= MAX_HISTORY_COUNT;
    }
}
""")

add_main("domain/service/SearchHistoryDomainService.java", """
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
""")

add_main("domain/service/HotKeywordDomainService.java", """
package com.novaplay.module.search.domain.service;

import com.novaplay.module.search.domain.enums.SearchType;
import com.novaplay.module.search.domain.model.HotKeyword;
import com.novaplay.module.search.domain.model.HotKeywordFactory;
import com.novaplay.module.search.domain.model.Keyword;
import com.novaplay.module.search.domain.repository.HotKeywordRepository;
import java.time.LocalDateTime;

public class HotKeywordDomainService {
    private final HotKeywordRepository hotKeywordRepository;

    public HotKeywordDomainService(HotKeywordRepository hotKeywordRepository) {
        this.hotKeywordRepository = hotKeywordRepository;
    }

    public HotKeyword increment(String keyword, SearchType searchType, long delta, LocalDateTime now) {
        Keyword kw = Keyword.of(keyword);
        return hotKeywordRepository.findByNormalizedKeyword(kw.getNormalizedValue(), searchType)
                .map(existing -> {
                    existing.incrementSearch(delta, now);
                    hotKeywordRepository.update(existing);
                    return existing;
                })
                .orElseGet(() -> {
                    HotKeyword created = HotKeywordFactory.createAuto(keyword, searchType, now);
                    created.incrementSearch(delta, now);
                    return hotKeywordRepository.save(created);
                });
    }
}
""")

add_main("domain/service/SearchTagDomainService.java", """
package com.novaplay.module.search.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.search.domain.enums.SearchErrorCode;
import com.novaplay.module.search.domain.enums.SearchTagSource;
import com.novaplay.module.search.domain.enums.SearchTagStatus;
import com.novaplay.module.search.domain.enums.TargetType;
import com.novaplay.module.search.domain.model.SearchTag;
import com.novaplay.module.search.domain.model.SearchTagFactory;
import com.novaplay.module.search.domain.repository.SearchTagRepository;

public class SearchTagDomainService {
    private final SearchTagRepository searchTagRepository;

    public SearchTagDomainService(SearchTagRepository searchTagRepository) {
        this.searchTagRepository = searchTagRepository;
    }

    public SearchTag upsert(String tagCode, String tagName, SearchTagStatus status) {
        return searchTagRepository.findByCode(tagCode)
                .map(existing -> {
                    existing.update(tagName, status);
                    searchTagRepository.update(existing);
                    return existing;
                })
                .orElseGet(() -> searchTagRepository.save(SearchTagFactory.create(tagCode, tagName)));
    }

    public SearchTag bind(Long tagId, TargetType targetType, Long targetId, SearchTagSource source) {
        SearchTag tag = searchTagRepository.findById(tagId)
                .orElseThrow(() -> new BusinessException(SearchErrorCode.SEARCH_TAG_NOT_FOUND));
        tag.bind(targetType, targetId, source);
        searchTagRepository.update(tag);
        return tag;
    }
}
""")

add_main("domain/service/SearchDomainService.java", """
package com.novaplay.module.search.domain.service;

import com.novaplay.module.search.domain.gateway.SearchGateway;
import com.novaplay.module.search.domain.model.SearchCondition;
import com.novaplay.module.search.domain.model.SearchResult;

public class SearchDomainService {
    private final SearchGateway searchGateway;

    public SearchDomainService(SearchGateway searchGateway) {
        this.searchGateway = searchGateway;
    }

    public SearchResult execute(SearchCondition condition) {
        return searchGateway.search(condition);
    }
}
""")

add_main("domain/service/SuggestDomainService.java", """
package com.novaplay.module.search.domain.service;

import com.novaplay.module.search.domain.gateway.SearchGateway;
import com.novaplay.module.search.domain.model.SearchSuggestion;
import java.util.List;

public class SuggestDomainService {
    private final SearchGateway searchGateway;

    public SuggestDomainService(SearchGateway searchGateway) {
        this.searchGateway = searchGateway;
    }

    public List<SearchSuggestion> suggest(String prefix, String searchType, int limit) {
        if (prefix == null || prefix.isBlank()) {
            return List.of();
        }
        return searchGateway.suggest(prefix, searchType, limit);
    }
}
""")

# ==================== PERSISTENCE DO + MAPPER ====================
TABLES = [
    ("SearchHistoryDO", "search_history", [
        ("Long", "userId"), ("String", "keyword"), ("String", "keywordNormalized"),
        ("String", "searchType"), ("Integer", "searchCount"), ("java.time.LocalDateTime", "lastSearchedAt"),
        ("String", "clientType"), ("String", "extJson"),
    ]),
    ("SearchHotWordDO", "search_hot_word", [
        ("String", "keyword"), ("String", "keywordNormalized"), ("String", "searchType"),
        ("Long", "hotScore"), ("Long", "searchCount"), ("Long", "clickCount"),
        ("java.math.BigDecimal", "ctr"), ("Integer", "rankNo"), ("String", "source"),
        ("Boolean", "pinned"), ("String", "status"), ("java.time.LocalDateTime", "lastSearchedAt"),
    ]),
    ("SearchTagDO", "search_tag", [
        ("String", "tagCode"), ("String", "tagName"), ("String", "tagGroup"),
        ("String", "iconUrl"), ("String", "color"), ("Integer", "sortOrder"),
        ("String", "source"), ("String", "status"), ("String", "description"), ("String", "extJson"),
    ]),
    ("SearchTagRelationDO", "search_tag_relation", [
        ("Long", "tagId"), ("String", "targetType"), ("Long", "targetId"),
        ("String", "tagSource"), ("Integer", "weight"),
    ]),
    ("SearchOutboxEventDO", "search_outbox_event", [
        ("String", "eventId"), ("String", "eventType"), ("String", "routingKey"),
        ("String", "payloadJson"), ("String", "status"), ("Integer", "retryCount"),
        ("java.time.LocalDateTime", "nextRetryAt"), ("java.time.LocalDateTime", "sentAt"),
        ("String", "errorMessage"),
    ]),
]

for cls, table, fields in TABLES:
    field_lines = "\n".join(f"    private {t} {n};" for t, n in fields)
    add_main(f"infrastructure/persistence/dataobject/{cls}.java", f"""
package com.novaplay.module.search.infrastructure.persistence.dataobject;

import com.baomidou.mybatisplus.annotation.TableName;
import com.novaplay.common.pojo.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("{table}")
public class {cls} extends BaseEntity {{
{field_lines}
}}
""")
    mapper = cls.replace("DO", "Mapper")
    add_main(f"infrastructure/persistence/mapper/{mapper}.java", f"""
package com.novaplay.module.search.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.search.infrastructure.persistence.dataobject.{cls};
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface {mapper} extends BaseMapper<{cls}> {{
}}
""")

# ==================== PERSISTENCE CONVERTER ====================
add_main("infrastructure/converter/SearchPersistenceConverter.java", """
package com.novaplay.module.search.infrastructure.converter;

import com.novaplay.module.search.domain.enums.*;
import com.novaplay.module.search.domain.model.*;
import com.novaplay.module.search.infrastructure.persistence.dataobject.*;
import java.util.List;
import java.util.stream.Collectors;

public final class SearchPersistenceConverter {
    private SearchPersistenceConverter() {}

    public static SearchHistoryDO toHistoryDO(SearchHistory h) {
        SearchHistoryDO d = new SearchHistoryDO();
        d.setId(h.getId());
        d.setUserId(h.getUserId());
        d.setKeyword(h.getKeyword().getValue());
        d.setKeywordNormalized(h.getKeyword().getNormalizedValue());
        d.setSearchType(h.getSearchType().name());
        d.setSearchCount(h.getSearchCount());
        d.setLastSearchedAt(h.getLastSearchedAt());
        d.setClientType(h.getClientType());
        d.setExtJson(h.getExtJson());
        return d;
    }

    public static SearchHistory toHistoryDomain(SearchHistoryDO d) {
        return SearchHistory.builder()
                .id(d.getId())
                .userId(d.getUserId())
                .keyword(Keyword.builder().value(d.getKeyword()).normalizedValue(d.getKeywordNormalized()).build())
                .searchType(SearchType.from(d.getSearchType()))
                .searchCount(d.getSearchCount() == null ? 0 : d.getSearchCount())
                .lastSearchedAt(d.getLastSearchedAt())
                .clientType(d.getClientType())
                .extJson(d.getExtJson())
                .deleted(d.getDeleted() != null && d.getDeleted() == 1)
                .build();
    }

    public static SearchHotWordDO toHotWordDO(HotKeyword h) {
        SearchHotWordDO d = new SearchHotWordDO();
        d.setId(h.getId());
        d.setKeyword(h.getKeyword().getValue());
        d.setKeywordNormalized(h.getKeyword().getNormalizedValue());
        d.setSearchType(h.getSearchType().name());
        d.setHotScore(h.getHotScore().getScore());
        d.setSearchCount(h.getHotScore().getSearchCount());
        d.setClickCount(h.getHotScore().getClickCount());
        d.setCtr(h.getHotScore().getCtr());
        d.setRankNo(h.getRankNo());
        d.setSource(h.getSource().name());
        d.setPinned(h.isPinned());
        d.setStatus(h.getStatus());
        d.setLastSearchedAt(h.getLastSearchedAt());
        return d;
    }

    public static HotKeyword toHotKeywordDomain(SearchHotWordDO d) {
        return HotKeyword.builder()
                .id(d.getId())
                .keyword(Keyword.builder().value(d.getKeyword()).normalizedValue(d.getKeywordNormalized()).build())
                .searchType(SearchType.from(d.getSearchType()))
                .hotScore(HotScore.builder()
                        .score(d.getHotScore() == null ? 0 : d.getHotScore())
                        .searchCount(d.getSearchCount() == null ? 0 : d.getSearchCount())
                        .clickCount(d.getClickCount() == null ? 0 : d.getClickCount())
                        .ctr(d.getCtr())
                        .build())
                .rankNo(d.getRankNo())
                .source(HotKeywordSource.valueOf(d.getSource()))
                .pinned(Boolean.TRUE.equals(d.getPinned()))
                .status(d.getStatus())
                .lastSearchedAt(d.getLastSearchedAt())
                .build();
    }

    public static SearchTagDO toTagDO(SearchTag t) {
        SearchTagDO d = new SearchTagDO();
        d.setId(t.getId());
        d.setTagCode(t.getTagCode());
        d.setTagName(t.getTagName());
        d.setTagGroup(t.getTagGroup());
        d.setIconUrl(t.getIconUrl());
        d.setColor(t.getColor());
        d.setSortOrder(t.getSortOrder());
        d.setSource(t.getSource().name());
        d.setStatus(t.getStatus().name());
        d.setDescription(t.getDescription());
        d.setExtJson(t.getExtJson());
        return d;
    }

    public static SearchTag toTagDomain(SearchTagDO d, List<SearchTagRelationDO> relations) {
        List<TagRelation> rels = relations == null ? List.of() : relations.stream()
                .map(r -> TagRelation.builder()
                        .id(r.getId()).tagId(r.getTagId())
                        .targetType(TargetType.from(r.getTargetType()))
                        .targetId(r.getTargetId())
                        .tagSource(SearchTagSource.valueOf(r.getTagSource()))
                        .weight(r.getWeight() == null ? 0 : r.getWeight())
                        .build())
                .collect(Collectors.toList());
        return SearchTag.builder()
                .id(d.getId()).tagCode(d.getTagCode()).tagName(d.getTagName())
                .tagGroup(d.getTagGroup()).iconUrl(d.getIconUrl()).color(d.getColor())
                .sortOrder(d.getSortOrder() == null ? 0 : d.getSortOrder())
                .source(SearchTagSource.valueOf(d.getSource()))
                .status(SearchTagStatus.valueOf(d.getStatus()))
                .description(d.getDescription()).extJson(d.getExtJson())
                .relations(rels)
                .build();
    }

    public static SearchTagRelationDO toRelationDO(TagRelation r) {
        SearchTagRelationDO d = new SearchTagRelationDO();
        d.setId(r.getId());
        d.setTagId(r.getTagId());
        d.setTargetType(r.getTargetType().name());
        d.setTargetId(r.getTargetId());
        d.setTagSource(r.getTagSource().name());
        d.setWeight(r.getWeight());
        return d;
    }

    public static SearchOutboxEventDO toOutboxDO(SearchOutboxEvent e) {
        SearchOutboxEventDO d = new SearchOutboxEventDO();
        d.setId(e.getId());
        d.setEventId(e.getEventId());
        d.setEventType(e.getEventType());
        d.setRoutingKey(e.getRoutingKey());
        d.setPayloadJson(e.getPayloadJson());
        d.setStatus(e.getStatus().name());
        d.setRetryCount(e.getRetryCount());
        d.setNextRetryAt(e.getNextRetryAt());
        d.setSentAt(e.getSentAt());
        d.setErrorMessage(e.getErrorMessage());
        return d;
    }

    public static SearchOutboxEvent toOutboxDomain(SearchOutboxEventDO d) {
        return SearchOutboxEvent.builder()
                .id(d.getId()).eventId(d.getEventId()).eventType(d.getEventType())
                .routingKey(d.getRoutingKey()).payloadJson(d.getPayloadJson())
                .status(OutboxStatus.valueOf(d.getStatus()))
                .retryCount(d.getRetryCount() == null ? 0 : d.getRetryCount())
                .nextRetryAt(d.getNextRetryAt()).sentAt(d.getSentAt())
                .errorMessage(d.getErrorMessage())
                .build();
    }
}
""")

# ==================== REPOSITORY IMPLS ====================
add_main("infrastructure/persistence/repository/SearchHistoryRepositoryImpl.java", f"""
package com.novaplay.module.search.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.search.domain.enums.SearchType;
import com.novaplay.module.search.domain.model.SearchHistory;
import com.novaplay.module.search.domain.repository.SearchHistoryRepository;
import com.novaplay.module.search.infrastructure.converter.SearchPersistenceConverter;
import com.novaplay.module.search.infrastructure.persistence.dataobject.SearchHistoryDO;
import com.novaplay.module.search.infrastructure.persistence.mapper.SearchHistoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class SearchHistoryRepositoryImpl implements SearchHistoryRepository {{
    private final SearchHistoryMapper mapper;

    @Override
    public Optional<SearchHistory> findById(Long id) {{
        SearchHistoryDO row = mapper.selectById(id);
        return row == null ? Optional.empty() : Optional.of(SearchPersistenceConverter.toHistoryDomain(row));
    }}

    @Override
    public Optional<SearchHistory> findByUserKeywordType(Long userId, String keywordNormalized, SearchType searchType) {{
        SearchHistoryDO row = mapper.selectOne(Wrappers.lambdaQuery(SearchHistoryDO.class)
                .eq(SearchHistoryDO::getUserId, userId)
                .eq(SearchHistoryDO::getKeywordNormalized, keywordNormalized)
                .eq(SearchHistoryDO::getSearchType, searchType.name())
                .last("LIMIT 1"));
        return row == null ? Optional.empty() : Optional.of(SearchPersistenceConverter.toHistoryDomain(row));
    }}

    @Override
    public List<SearchHistory> findByUserId(Long userId, int limit) {{
        return mapper.selectList(Wrappers.lambdaQuery(SearchHistoryDO.class)
                .eq(SearchHistoryDO::getUserId, userId)
                .orderByDesc(SearchHistoryDO::getLastSearchedAt)
                .last("LIMIT " + limit))
                .stream().map(SearchPersistenceConverter::toHistoryDomain).toList();
    }}

    @Override
    public SearchHistory save(SearchHistory history) {{
        SearchHistoryDO d = SearchPersistenceConverter.toHistoryDO(history);
        mapper.insert(d);
        return findById(d.getId()).orElseThrow();
    }}

    @Override
    public void update(SearchHistory history) {{
        SearchHistoryDO d = SearchPersistenceConverter.toHistoryDO(history);
        d.setId(history.getId());
        mapper.updateById(d);
    }}

    @Override
    public void deleteById(Long id) {{
        mapper.deleteById(id);
    }}

    @Override
    public void deleteAllByUserId(Long userId) {{
        mapper.delete(Wrappers.lambdaQuery(SearchHistoryDO.class).eq(SearchHistoryDO::getUserId, userId));
    }}

    @Override
    public long countByUserId(Long userId) {{
        return mapper.selectCount(Wrappers.lambdaQuery(SearchHistoryDO.class).eq(SearchHistoryDO::getUserId, userId));
    }}
}}
""")

add_main("infrastructure/persistence/repository/HotKeywordRepositoryImpl.java", """
package com.novaplay.module.search.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.search.domain.enums.SearchType;
import com.novaplay.module.search.domain.model.HotKeyword;
import com.novaplay.module.search.domain.repository.HotKeywordRepository;
import com.novaplay.module.search.infrastructure.converter.SearchPersistenceConverter;
import com.novaplay.module.search.infrastructure.persistence.dataobject.SearchHotWordDO;
import com.novaplay.module.search.infrastructure.persistence.mapper.SearchHotWordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class HotKeywordRepositoryImpl implements HotKeywordRepository {
    private final SearchHotWordMapper mapper;

    @Override
    public Optional<HotKeyword> findById(Long id) {
        SearchHotWordDO row = mapper.selectById(id);
        return row == null ? Optional.empty() : Optional.of(SearchPersistenceConverter.toHotKeywordDomain(row));
    }

    @Override
    public Optional<HotKeyword> findByNormalizedKeyword(String keywordNormalized, SearchType searchType) {
        SearchHotWordDO row = mapper.selectOne(Wrappers.lambdaQuery(SearchHotWordDO.class)
                .eq(SearchHotWordDO::getKeywordNormalized, keywordNormalized)
                .eq(SearchHotWordDO::getSearchType, searchType.name())
                .last("LIMIT 1"));
        return row == null ? Optional.empty() : Optional.of(SearchPersistenceConverter.toHotKeywordDomain(row));
    }

    @Override
    public List<HotKeyword> findTopByType(SearchType searchType, int limit) {
        return mapper.selectList(Wrappers.lambdaQuery(SearchHotWordDO.class)
                .eq(SearchHotWordDO::getSearchType, searchType.name())
                .eq(SearchHotWordDO::getStatus, "ENABLED")
                .orderByDesc(SearchHotWordDO::getHotScore)
                .last("LIMIT " + limit))
                .stream().map(SearchPersistenceConverter::toHotKeywordDomain).toList();
    }

    @Override
    public HotKeyword save(HotKeyword keyword) {
        SearchHotWordDO d = SearchPersistenceConverter.toHotWordDO(keyword);
        mapper.insert(d);
        return findById(d.getId()).orElseThrow();
    }

    @Override
    public void update(HotKeyword keyword) {
        SearchHotWordDO d = SearchPersistenceConverter.toHotWordDO(keyword);
        d.setId(keyword.getId());
        mapper.updateById(d);
    }
}
""")

add_main("infrastructure/persistence/repository/SearchTagRepositoryImpl.java", """
package com.novaplay.module.search.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.search.domain.model.SearchTag;
import com.novaplay.module.search.domain.model.TagRelation;
import com.novaplay.module.search.domain.repository.SearchTagRepository;
import com.novaplay.module.search.infrastructure.converter.SearchPersistenceConverter;
import com.novaplay.module.search.infrastructure.persistence.dataobject.SearchTagDO;
import com.novaplay.module.search.infrastructure.persistence.dataobject.SearchTagRelationDO;
import com.novaplay.module.search.infrastructure.persistence.mapper.SearchTagMapper;
import com.novaplay.module.search.infrastructure.persistence.mapper.SearchTagRelationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class SearchTagRepositoryImpl implements SearchTagRepository {
    private final SearchTagMapper tagMapper;
    private final SearchTagRelationMapper relationMapper;

    @Override
    public Optional<SearchTag> findById(Long id) {
        SearchTagDO row = tagMapper.selectById(id);
        if (row == null) return Optional.empty();
        return Optional.of(loadAggregate(row));
    }

    @Override
    public Optional<SearchTag> findByCode(String tagCode) {
        SearchTagDO row = tagMapper.selectOne(Wrappers.lambdaQuery(SearchTagDO.class)
                .eq(SearchTagDO::getTagCode, tagCode).last("LIMIT 1"));
        if (row == null) return Optional.empty();
        return Optional.of(loadAggregate(row));
    }

    @Override
    public List<SearchTag> findEnabled() {
        return tagMapper.selectList(Wrappers.lambdaQuery(SearchTagDO.class)
                .eq(SearchTagDO::getStatus, "ENABLED")
                .orderByAsc(SearchTagDO::getSortOrder))
                .stream().map(this::loadAggregate).toList();
    }

    @Override
    public SearchTag save(SearchTag tag) {
        SearchTagDO d = SearchPersistenceConverter.toTagDO(tag);
        tagMapper.insert(d);
        for (TagRelation rel : tag.getRelations()) {
            SearchTagRelationDO rd = SearchPersistenceConverter.toRelationDO(rel);
            rd.setTagId(d.getId());
            relationMapper.insert(rd);
        }
        return findById(d.getId()).orElseThrow();
    }

    @Override
    public void update(SearchTag tag) {
        SearchTagDO d = SearchPersistenceConverter.toTagDO(tag);
        d.setId(tag.getId());
        tagMapper.updateById(d);
        for (TagRelation rel : tag.getRelations()) {
            if (rel.getId() == null) {
                SearchTagRelationDO rd = SearchPersistenceConverter.toRelationDO(rel);
                rd.setTagId(tag.getId());
                relationMapper.insert(rd);
            }
        }
    }

    private SearchTag loadAggregate(SearchTagDO row) {
        List<SearchTagRelationDO> relations = relationMapper.selectList(
                Wrappers.lambdaQuery(SearchTagRelationDO.class).eq(SearchTagRelationDO::getTagId, row.getId()));
        return SearchPersistenceConverter.toTagDomain(row, relations);
    }
}
""")

add_main("infrastructure/persistence/repository/SearchOutboxRepositoryImpl.java", """
package com.novaplay.module.search.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.novaplay.module.search.domain.enums.OutboxStatus;
import com.novaplay.module.search.domain.model.SearchOutboxEvent;
import com.novaplay.module.search.domain.repository.SearchOutboxRepository;
import com.novaplay.module.search.infrastructure.converter.SearchPersistenceConverter;
import com.novaplay.module.search.infrastructure.persistence.dataobject.SearchOutboxEventDO;
import com.novaplay.module.search.infrastructure.persistence.mapper.SearchOutboxEventMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Repository;
import javax.sql.DataSource;
import java.time.LocalDateTime;
import java.util.List;

@Repository
@RequiredArgsConstructor
@ConditionalOnBean(DataSource.class)
public class SearchOutboxRepositoryImpl implements SearchOutboxRepository {
    private final SearchOutboxEventMapper mapper;

    @Override
    public SearchOutboxEvent save(SearchOutboxEvent event) {
        SearchOutboxEventDO d = SearchPersistenceConverter.toOutboxDO(event);
        mapper.insert(d);
        return SearchPersistenceConverter.toOutboxDomain(mapper.selectById(d.getId()));
    }

    @Override
    public void update(SearchOutboxEvent event) {
        SearchOutboxEventDO d = SearchPersistenceConverter.toOutboxDO(event);
        d.setId(event.getId());
        mapper.updateById(d);
    }

    @Override
    public List<SearchOutboxEvent> findPending(LocalDateTime before, int limit) {
        return mapper.selectList(Wrappers.lambdaQuery(SearchOutboxEventDO.class)
                .eq(SearchOutboxEventDO::getStatus, OutboxStatus.PENDING.name())
                .and(w -> w.isNull(SearchOutboxEventDO::getNextRetryAt)
                        .or().le(SearchOutboxEventDO::getNextRetryAt, before))
                .orderByAsc(SearchOutboxEventDO::getCreateTime)
                .last("LIMIT " + limit))
                .stream().map(SearchPersistenceConverter::toOutboxDomain).toList();
    }
}
""")

# ==================== INFRASTRUCTURE GATEWAYS ====================
add_main("infrastructure/gateway/SearchGatewayImpl.java", f"""
package com.novaplay.module.search.infrastructure.gateway;

import com.novaplay.framework.es.dto.SearchRequest;
import com.novaplay.framework.es.dto.SearchResponse;
import com.novaplay.framework.es.dto.SuggestRequest;
import com.novaplay.framework.es.dto.SuggestResponse;
import com.novaplay.framework.es.spi.SearchProvider;
import com.novaplay.module.search.domain.enums.SearchType;
import com.novaplay.module.search.domain.gateway.SearchGateway;
import com.novaplay.module.search.domain.model.SearchCondition;
import com.novaplay.module.search.domain.model.SearchResult;
import com.novaplay.module.search.domain.model.SearchSuggestion;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
{P}
@RequiredArgsConstructor
public class SearchGatewayImpl implements SearchGateway {{
    private final SearchProvider searchProvider;

    @Override
    public SearchResult search(SearchCondition condition) {{
        SearchType type = condition.getSearchTypes() == null || condition.getSearchTypes().isEmpty()
                ? SearchType.GLOBAL : condition.getSearchTypes().get(0);
        SearchRequest request = SearchRequest.builder()
                .index(indexFor(type))
                .keyword(condition.getKeyword())
                .searchTypes(condition.getSearchTypes() == null ? null :
                        condition.getSearchTypes().stream().map(Enum::name).toList())
                .filters(condition.getFilters())
                .pageNum(Math.max(1, condition.getPage()))
                .pageSize(Math.max(1, condition.getSize()))
                .build();
        SearchResponse response = searchProvider.search(request);
        return SearchResult.builder()
                .total(response.getTotal())
                .took(response.getTook())
                .page(condition.getPage())
                .size(condition.getSize())
                .items(response.getItems() == null ? List.of() : response.getItems().stream()
                        .map(item -> SearchResult.SearchResultItem.builder()
                                .docType(item.getType())
                                .title(item.getTitle())
                                .score(item.getScore())
                                .highlight(item.getHighlight())
                                .build())
                        .collect(Collectors.toList()))
                .aggregations(response.getAggregations())
                .build();
    }}

    @Override
    public List<SearchSuggestion> suggest(String prefix, String searchType, int limit) {{
        SuggestRequest request = SuggestRequest.builder()
                .index(indexFor(SearchType.from(searchType)))
                .text(prefix)
                .size(limit)
                .build();
        SuggestResponse response = searchProvider.suggest(request);
        if (response.getSuggestions() == null) return List.of();
        return response.getSuggestions().stream()
                .map(s -> SearchSuggestion.builder()
                        .text(s.getTitle())
                        .type(s.getType())
                        .score(s.getScore() == null ? 0 : s.getScore())
                        .build())
                .collect(Collectors.toList());
    }}

    private String indexFor(SearchType type) {{
        return switch (type) {{
            case GAME -> "game_index";
            case COMPANION -> "companion_index";
            case SERVICE -> "service_index";
            case STUDIO -> "studio_index";
            case REVIEW -> "review_index";
            default -> "global_index";
        }};
    }}
}}
""")

add_main("infrastructure/cache/SearchCacheGatewayImpl.java", f"""
package com.novaplay.module.search.infrastructure.cache;

import com.novaplay.common.cache.CacheService;
import com.novaplay.module.search.application.support.SearchCacheKeys;
import com.novaplay.module.search.domain.gateway.SearchCacheGateway;
import com.novaplay.module.search.domain.model.HotKeyword;
import com.novaplay.module.search.domain.model.SearchHistory;
import com.novaplay.module.search.domain.model.SearchResult;
import com.novaplay.module.search.domain.model.SearchSuggestion;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Optional;

@Component
{P}
@RequiredArgsConstructor
public class SearchCacheGatewayImpl implements SearchCacheGateway {{
    private final CacheService cacheService;

    @Override public void evictHistory(Long userId) {{ cacheService.delete(SearchCacheKeys.history(userId)); }}
    @Override public Optional<List<SearchHistory>> getHistory(Long userId) {{
        return cacheService.get(SearchCacheKeys.history(userId), List.class).map(v -> (List<SearchHistory>) v);
    }}
    @Override public void putHistory(Long userId, List<SearchHistory> histories) {{
        cacheService.set(SearchCacheKeys.history(userId), histories, SearchCacheKeys.HISTORY_TTL);
    }}
    @Override public void evictHot() {{ cacheService.delete(SearchCacheKeys.hot()); }}
    @Override public Optional<List<HotKeyword>> getHot() {{
        return cacheService.get(SearchCacheKeys.hot(), List.class).map(v -> (List<HotKeyword>) v);
    }}
    @Override public void putHot(List<HotKeyword> keywords) {{
        cacheService.set(SearchCacheKeys.hot(), keywords, SearchCacheKeys.HOT_TTL);
    }}
    @Override public void evictSuggest(String prefix) {{ cacheService.delete(SearchCacheKeys.suggest(prefix)); }}
    @Override public Optional<List<SearchSuggestion>> getSuggest(String prefix) {{
        return cacheService.get(SearchCacheKeys.suggest(prefix), List.class).map(v -> (List<SearchSuggestion>) v);
    }}
    @Override public void putSuggest(String prefix, List<SearchSuggestion> suggestions) {{
        cacheService.set(SearchCacheKeys.suggest(prefix), suggestions, SearchCacheKeys.SUGGEST_TTL);
    }}
    @Override public void evictSearchCache(String queryHash) {{ cacheService.delete(SearchCacheKeys.searchCache(queryHash)); }}
    @Override public Optional<SearchResult> getSearchCache(String queryHash) {{
        return cacheService.get(SearchCacheKeys.searchCache(queryHash), SearchResult.class);
    }}
    @Override public void putSearchCache(String queryHash, SearchResult result) {{
        cacheService.set(SearchCacheKeys.searchCache(queryHash), result, SearchCacheKeys.SEARCH_CACHE_TTL);
    }}
}}
""")

add_main("infrastructure/cache/StatisticsGatewayImpl.java", f"""
package com.novaplay.module.search.infrastructure.cache;

import com.novaplay.common.cache.CacheService;
import com.novaplay.module.search.application.support.SearchCacheKeys;
import com.novaplay.module.search.domain.gateway.StatisticsGateway;
import com.novaplay.module.search.domain.model.SearchStatistics;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.util.Optional;

@Component
{P}
@RequiredArgsConstructor
public class StatisticsGatewayImpl implements StatisticsGateway {{
    private final CacheService cacheService;

    @Override
    public void put(SearchStatistics statistics) {{
        cacheService.set(SearchCacheKeys.statistics(statistics.getDimension(), statistics.getKey()),
                statistics, SearchCacheKeys.STATISTICS_TTL);
    }}

    @Override
    public Optional<SearchStatistics> get(String dimension, String key) {{
        return cacheService.get(SearchCacheKeys.statistics(dimension, key), SearchStatistics.class);
    }}

    @Override
    public void evict(String dimension, String key) {{
        cacheService.delete(SearchCacheKeys.statistics(dimension, key));
    }}
}}
""")

add_main("infrastructure/gateway/CompanionIndexGatewayImpl.java", f"""
package com.novaplay.module.search.infrastructure.gateway;

import com.novaplay.module.companion.api.CompanionQueryApi;
import com.novaplay.module.companion.api.dto.CompanionBriefDTO;
import com.novaplay.module.search.domain.gateway.CompanionIndexGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Component("searchCompanionIndexGateway")
{P}
@RequiredArgsConstructor
public class CompanionIndexGatewayImpl implements CompanionIndexGateway {{
    private final CompanionQueryApi companionQueryApi;

    @Override
    public Optional<Map<String, Object>> fetchCompanion(Long companionId) {{
        CompanionBriefDTO dto = companionQueryApi.getBrief(companionId);
        if (dto == null) return Optional.empty();
        Map<String, Object> map = new HashMap<>();
        map.put("bizId", dto.getCompanionId());
        map.put("title", dto.getNickname());
        map.put("docType", "COMPANION");
        return Optional.of(map);
    }}

    @Override
    public Optional<Map<String, Object>> fetchService(Long serviceId) {{
        return Optional.empty();
    }}
}}
""")

add_main("infrastructure/gateway/SearchStubCompanionGateway.java", f"""
package com.novaplay.module.search.infrastructure.gateway;

import com.novaplay.module.search.domain.gateway.CompanionIndexGateway;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.Optional;

@Component("searchCompanionIndexGateway")
{PS}
public class SearchStubCompanionGateway implements CompanionIndexGateway {{
    @Override public Optional<Map<String, Object>> fetchCompanion(Long companionId) {{ return Optional.empty(); }}
    @Override public Optional<Map<String, Object>> fetchService(Long serviceId) {{ return Optional.empty(); }}
}}
""")

add_main("infrastructure/support/SearchMqConstants.java", """
package com.novaplay.module.search.infrastructure.support;

public final class SearchMqConstants {
    private SearchMqConstants() {}
    public static final String SEARCH_EXCHANGE = "novaplay.search.exchange";
    public static final String INDEX_QUEUE = "novaplay.search.index.queue";
}
""")

# ==================== MQ ====================
add_main("infrastructure/mq/SearchIndexConsumer.java", f"""
package com.novaplay.module.search.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.framework.mq.consumer.AbstractEventConsumer;
import com.novaplay.module.search.application.service.SearchIndexApplicationService;
import com.novaplay.module.search.infrastructure.support.SearchMqConstants;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Slf4j
@Component("searchIndexConsumer")
{P}
public class SearchIndexConsumer extends AbstractEventConsumer<SearchIndexConsumer.Payload> {{
    public static final String QUEUE = SearchMqConstants.INDEX_QUEUE;

    private final SearchIndexApplicationService indexService;

    public SearchIndexConsumer(SearchIndexApplicationService indexService) {{
        super(Payload.class);
        this.indexService = indexService;
    }}

    @Override
    protected void handleEvent(EventEnvelope<Payload> envelope) {{
        Payload payload = envelope.getPayload();
        if (payload == null) {{
            log.warn("SearchIndexConsumer received empty payload");
            return;
        }}
        indexService.handleIndexEvent(envelope.getEventType(), payload.getBizId(), envelope.getEventId());
    }}

    @Data
    public static class Payload {{
        private Long bizId;
        private String bizType;
        private Long companionId;
        private Long serviceId;
        private Long gameId;
        private Long studioId;
        private Long reviewId;
    }}
}}
""")

add_main("infrastructure/mq/SearchEventRelay.java", f"""
package com.novaplay.module.search.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.common.mq.MqPublisher;
import com.novaplay.module.search.api.event.SearchEventTopics;
import com.novaplay.module.search.domain.event.*;
import com.novaplay.module.search.infrastructure.support.SearchMqConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
{P}
@RequiredArgsConstructor
public class SearchEventRelay {{
    private final ObjectProvider<MqPublisher> mqPublisherProvider;

    @EventListener
    public void on(HotKeywordUpdatedEvent e) {{ relay(SearchEventTopics.HOT_UPDATED, e); }}

    @EventListener
    public void on(SearchStatisticsChangedEvent e) {{ relay(SearchEventTopics.STATISTICS_CHANGED, e); }}

    @EventListener
    public void on(SuggestUpdatedEvent e) {{ relay(SearchEventTopics.SUGGEST_UPDATED, e); }}

    private void relay(String routingKey, Object event) {{
        MqPublisher publisher = mqPublisherProvider.getIfAvailable();
        if (publisher == null) {{
            log.debug("MqPublisher unavailable, skip relaying to {{}}", routingKey);
            return;
        }}
        try {{
            publisher.publish(SearchMqConstants.SEARCH_EXCHANGE, routingKey,
                    EventEnvelope.of(event.getClass().getSimpleName(), event));
        }} catch (Exception ex) {{
            log.error("Failed to relay to {{}}", routingKey, ex);
        }}
    }}
}}
""")

add_main("infrastructure/mq/SearchOutboxRelay.java", f"""
package com.novaplay.module.search.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.common.mq.MqPublisher;
import com.novaplay.module.search.domain.model.SearchOutboxEvent;
import com.novaplay.module.search.infrastructure.support.SearchMqConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Slf4j
@Component
{P}
@RequiredArgsConstructor
public class SearchOutboxRelay {{
    private final ObjectProvider<MqPublisher> mqPublisherProvider;

    public boolean relay(SearchOutboxEvent event) {{
        MqPublisher publisher = mqPublisherProvider.getIfAvailable();
        if (publisher == null) {{
            log.debug("MqPublisher unavailable, skip outbox relay");
            return false;
        }}
        try {{
            publisher.publish(SearchMqConstants.SEARCH_EXCHANGE, event.getRoutingKey(),
                    EventEnvelope.of(event.getEventType(), event.getPayloadJson()));
            event.markSent(LocalDateTime.now());
            return true;
        }} catch (Exception ex) {{
            log.error("Failed to relay outbox event {{}}", event.getEventId(), ex);
            event.markFailed(ex.getMessage(), LocalDateTime.now().plusSeconds(30));
            return false;
        }}
    }}
}}
""")

add_main("infrastructure/mq/SearchOutboxScheduler.java", f"""
package com.novaplay.module.search.infrastructure.mq;

import com.novaplay.module.search.domain.model.SearchOutboxEvent;
import com.novaplay.module.search.domain.repository.SearchOutboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
{P}
@RequiredArgsConstructor
public class SearchOutboxScheduler {{
    private final SearchOutboxRepository outboxRepository;
    private final SearchOutboxRelay outboxRelay;

    @Scheduled(fixedDelayString = "${{search.outbox.poll-interval-ms:5000}}")
    public void poll() {{
        List<SearchOutboxEvent> pending = outboxRepository.findPending(LocalDateTime.now(), 50);
        for (SearchOutboxEvent event : pending) {{
            outboxRelay.relay(event);
            outboxRepository.update(event);
        }}
    }}
}}
""")

# ==================== APPLICATION SUPPORT ====================
add_main("application/support/SearchCacheKeys.java", """
package com.novaplay.module.search.application.support;

import java.time.Duration;

public final class SearchCacheKeys {
    private SearchCacheKeys() {}

    public static final Duration HISTORY_TTL = Duration.ofDays(7);
    public static final Duration HOT_TTL = Duration.ofHours(1);
    public static final Duration SUGGEST_TTL = Duration.ofMinutes(30);
    public static final Duration STATISTICS_TTL = Duration.ofMinutes(10);
    public static final Duration SEARCH_CACHE_TTL = Duration.ofMinutes(5);

    public static String history(Long userId) { return "search:history:" + userId; }
    public static String hot() { return "search:hot"; }
    public static String suggest(String prefix) { return "search:suggest:" + prefix; }
    public static String statistics(String dimension, String key) { return "search:statistics:" + dimension + ":" + key; }
    public static String searchCache(String queryHash) { return "search:cache:" + queryHash; }
}
""")

exec(open(Path(__file__).with_name("_generate_search_biz_rest2.py"), encoding="utf-8").read())
