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
