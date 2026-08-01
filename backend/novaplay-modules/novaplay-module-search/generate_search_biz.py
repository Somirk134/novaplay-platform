#!/usr/bin/env python3
"""Generate novaplay-module-search-biz implementation files."""
from __future__ import annotations

from pathlib import Path
import textwrap

BASE_DIR = Path(__file__).parent / "novaplay-module-search-biz"
MAIN = BASE_DIR / "src" / "main" / "java" / "com" / "novaplay" / "module" / "search"
TEST = BASE_DIR / "src" / "test" / "java" / "com" / "novaplay" / "module" / "search"
POM = BASE_DIR / "pom.xml"

main_files: dict[str, str] = {}
test_files: dict[str, str] = {}

P = '@Profile("!standalone")'
PS = '@Profile("standalone")'


def J(s: str) -> str:
    """Replace profile placeholders without interpreting Java braces."""
    return s.replace("{P}", P).replace("{PS}", PS)


def add_main(rel: str, content: str) -> None:
    main_files[rel] = textwrap.dedent(content).strip() + "\n"


def add_test(rel: str, content: str) -> None:
    test_files[rel] = textwrap.dedent(content).strip() + "\n"


# ==================== DOMAIN ENUMS ====================
add_main("domain/enums/SearchType.java", """
package com.novaplay.module.search.domain.enums;

public enum SearchType {
    GLOBAL, GAME, COMPANION, SERVICE, STUDIO, REVIEW;

    public static SearchType from(String value) {
        if (value == null || value.isBlank()) return GLOBAL;
        return SearchType.valueOf(value.toUpperCase());
    }
}
""")

add_main("domain/enums/SearchTagStatus.java", """
package com.novaplay.module.search.domain.enums;

public enum SearchTagStatus {
    ENABLED, DISABLED
}
""")

add_main("domain/enums/SearchTagSource.java", """
package com.novaplay.module.search.domain.enums;

public enum SearchTagSource {
    MANUAL, AUTO, SYNC
}
""")

add_main("domain/enums/HotKeywordSource.java", """
package com.novaplay.module.search.domain.enums;

public enum HotKeywordSource {
    AUTO, MANUAL
}
""")

add_main("domain/enums/TargetType.java", """
package com.novaplay.module.search.domain.enums;

public enum TargetType {
    COMPANION, SERVICE, USER;

    public static TargetType from(String value) {
        return TargetType.valueOf(value.toUpperCase());
    }
}
""")

add_main("domain/enums/SortType.java", """
package com.novaplay.module.search.domain.enums;

public enum SortType {
    RELEVANCE, PRICE_ASC, PRICE_DESC, RATING_DESC, ORDER_COUNT_DESC, UPDATE_TIME_DESC;

    public static SortType from(String value) {
        if (value == null || value.isBlank()) return RELEVANCE;
        return SortType.valueOf(value.toUpperCase());
    }
}
""")

add_main("domain/enums/OutboxStatus.java", """
package com.novaplay.module.search.domain.enums;

public enum OutboxStatus {
    PENDING, SENT, FAILED
}
""")

add_main("domain/enums/SearchErrorCode.java", """
package com.novaplay.module.search.domain.enums;

import com.novaplay.common.enums.ErrorCode;

public enum SearchErrorCode implements ErrorCode {
    SEARCH_HISTORY_NOT_FOUND(102001, "搜索历史不存在"),
    SEARCH_TAG_NOT_FOUND(102002, "搜索标签不存在"),
    HOT_KEYWORD_NOT_FOUND(102003, "热门词不存在"),
    INVALID_SEARCH_TYPE(102004, "无效的搜索类型"),
    KEYWORD_EMPTY(102005, "搜索关键词不能为空"),
    PERMISSION_DENIED(102006, "无权操作"),
    INVALID_TAG_STATUS(102007, "标签状态不允许该操作"),
    DUPLICATE_TAG_RELATION(102008, "标签关联已存在"),
    INVALID_HOT_KEYWORD_STATUS(102009, "热词状态不允许该操作");

    private final int code;
    private final String message;

    SearchErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    @Override public int getCode() { return code; }
    @Override public String getMessage() { return message; }
}
""")

# ==================== DOMAIN MODELS ====================
add_main("domain/model/Keyword.java", """
package com.novaplay.module.search.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.search.domain.enums.SearchErrorCode;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Keyword {
    private final String value;
    private final String normalizedValue;

    public static Keyword of(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new BusinessException(SearchErrorCode.KEYWORD_EMPTY);
        }
        String trimmed = raw.trim();
        return Keyword.builder().value(trimmed).normalizedValue(trimmed.toLowerCase()).build();
    }
}
""")

add_main("domain/model/HotScore.java", """
package com.novaplay.module.search.domain.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class HotScore {
    private long score;
    private long searchCount;
    private long clickCount;
    private BigDecimal ctr;

    public void incrementSearch(long delta) {
        searchCount += delta;
        score += delta;
        recalculateCtr();
    }

    public void incrementClick(long delta) {
        clickCount += delta;
        recalculateCtr();
    }

    private void recalculateCtr() {
        if (searchCount <= 0) {
            ctr = BigDecimal.ZERO;
            return;
        }
        ctr = BigDecimal.valueOf(clickCount).divide(BigDecimal.valueOf(searchCount), 4, RoundingMode.HALF_UP);
    }
}
""")

add_main("domain/model/SearchHistory.java", """
package com.novaplay.module.search.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.search.domain.enums.SearchErrorCode;
import com.novaplay.module.search.domain.enums.SearchType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class SearchHistory {
    private Long id;
    private Long userId;
    private Keyword keyword;
    private SearchType searchType;
    private int searchCount;
    private LocalDateTime lastSearchedAt;
    private String clientType;
    private String extJson;
    private boolean deleted;

    public static SearchHistory create(Long userId, Keyword keyword, SearchType searchType,
                                       String clientType, LocalDateTime now) {
        return SearchHistory.builder()
                .userId(userId)
                .keyword(keyword)
                .searchType(searchType)
                .searchCount(1)
                .lastSearchedAt(now)
                .clientType(clientType)
                .deleted(false)
                .build();
    }

    public void recordAgain(LocalDateTime now) {
        searchCount++;
        lastSearchedAt = now;
    }

    public void markDeleted() {
        if (deleted) {
            throw new BusinessException(SearchErrorCode.SEARCH_HISTORY_NOT_FOUND);
        }
        deleted = true;
    }
}
""")

add_main("domain/model/SearchHistoryFactory.java", """
package com.novaplay.module.search.domain.model;

import com.novaplay.module.search.domain.enums.SearchType;

public final class SearchHistoryFactory {
    private SearchHistoryFactory() {}

    public static SearchHistory create(Long userId, String keyword, SearchType searchType,
                                       String clientType, java.time.LocalDateTime now) {
        return SearchHistory.create(userId, Keyword.of(keyword), searchType, clientType, now);
    }
}
""")

add_main("domain/model/HotKeyword.java", """
package com.novaplay.module.search.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.search.domain.enums.HotKeywordSource;
import com.novaplay.module.search.domain.enums.SearchErrorCode;
import com.novaplay.module.search.domain.enums.SearchType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class HotKeyword {
    private Long id;
    private Keyword keyword;
    private SearchType searchType;
    private HotScore hotScore;
    private Integer rankNo;
    private HotKeywordSource source;
    private boolean pinned;
    private String status;
    private LocalDateTime lastSearchedAt;

    public static HotKeyword createAuto(Keyword keyword, SearchType searchType, LocalDateTime now) {
        return HotKeyword.builder()
                .keyword(keyword)
                .searchType(searchType)
                .hotScore(HotScore.builder().score(0).searchCount(0).clickCount(0)
                        .ctr(java.math.BigDecimal.ZERO).build())
                .source(HotKeywordSource.AUTO)
                .pinned(false)
                .status("ENABLED")
                .lastSearchedAt(now)
                .build();
    }

    public void incrementSearch(long delta, LocalDateTime now) {
        hotScore.incrementSearch(delta);
        lastSearchedAt = now;
    }

    public void pin() {
        pinned = true;
        source = HotKeywordSource.MANUAL;
    }

    public void disable() {
        if ("DISABLED".equals(status)) {
            throw new BusinessException(SearchErrorCode.INVALID_HOT_KEYWORD_STATUS);
        }
        status = "DISABLED";
    }

    public void enable() {
        status = "ENABLED";
    }

    public boolean isEnabled() {
        return "ENABLED".equals(status);
    }
}
""")

add_main("domain/model/HotKeywordFactory.java", """
package com.novaplay.module.search.domain.model;

import com.novaplay.module.search.domain.enums.SearchType;

public final class HotKeywordFactory {
    private HotKeywordFactory() {}

    public static HotKeyword createAuto(String keyword, SearchType searchType, java.time.LocalDateTime now) {
        return HotKeyword.createAuto(Keyword.of(keyword), searchType, now);
    }
}
""")

add_main("domain/model/TagRelation.java", """
package com.novaplay.module.search.domain.model;

import com.novaplay.module.search.domain.enums.SearchTagSource;
import com.novaplay.module.search.domain.enums.TargetType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class TagRelation {
    private Long id;
    private Long tagId;
    private TargetType targetType;
    private Long targetId;
    private SearchTagSource tagSource;
    private int weight;
}
""")

add_main("domain/model/SearchTag.java", """
package com.novaplay.module.search.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.search.domain.enums.SearchErrorCode;
import com.novaplay.module.search.domain.enums.SearchTagSource;
import com.novaplay.module.search.domain.enums.SearchTagStatus;
import com.novaplay.module.search.domain.enums.TargetType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import java.util.ArrayList;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class SearchTag {
    @Builder.Default private List<TagRelation> relations = new ArrayList<>();
    private Long id;
    private String tagCode;
    private String tagName;
    private String tagGroup;
    private String iconUrl;
    private String color;
    private int sortOrder;
    private SearchTagSource source;
    private SearchTagStatus status;
    private String description;
    private String extJson;

    public static SearchTag create(String tagCode, String tagName, SearchTagSource source) {
        return SearchTag.builder()
                .tagCode(tagCode)
                .tagName(tagName)
                .sortOrder(0)
                .source(source)
                .status(SearchTagStatus.ENABLED)
                .relations(new ArrayList<>())
                .build();
    }

    public void update(String tagName, SearchTagStatus status) {
        if (tagName != null && !tagName.isBlank()) this.tagName = tagName;
        if (status != null) this.status = status;
    }

    public void disable() {
        if (status == SearchTagStatus.DISABLED) {
            throw new BusinessException(SearchErrorCode.INVALID_TAG_STATUS);
        }
        status = SearchTagStatus.DISABLED;
    }

    public TagRelation bind(TargetType targetType, Long targetId, SearchTagSource tagSource) {
        boolean exists = relations.stream().anyMatch(r ->
                r.getTargetType() == targetType && r.getTargetId().equals(targetId));
        if (exists) {
            throw new BusinessException(SearchErrorCode.DUPLICATE_TAG_RELATION);
        }
        TagRelation relation = TagRelation.builder()
                .tagId(id).targetType(targetType).targetId(targetId)
                .tagSource(tagSource).weight(0).build();
        relations.add(relation);
        return relation;
    }
}
""")

add_main("domain/model/SearchTagFactory.java", """
package com.novaplay.module.search.domain.model;

import com.novaplay.module.search.domain.enums.SearchTagSource;

public final class SearchTagFactory {
    private SearchTagFactory() {}

    public static SearchTag create(String tagCode, String tagName) {
        return SearchTag.create(tagCode, tagName, SearchTagSource.MANUAL);
    }
}
""")

add_main("domain/model/SearchCondition.java", """
package com.novaplay.module.search.domain.model;

import com.novaplay.module.search.domain.enums.SearchType;
import com.novaplay.module.search.domain.enums.SortType;
import lombok.Builder;
import lombok.Getter;
import java.util.List;
import java.util.Map;

@Getter
@Builder
public class SearchCondition {
    private String keyword;
    private List<SearchType> searchTypes;
    private Map<String, Object> filters;
    private SortType sortType;
    private int page;
    private int size;
}
""")

add_main("domain/model/SearchResult.java", """
package com.novaplay.module.search.domain.model;

import lombok.Builder;
import lombok.Getter;
import java.util.List;
import java.util.Map;

@Getter
@Builder
public class SearchResult {
    private long total;
    private long took;
    private int page;
    private int size;
    private List<SearchResultItem> items;
    private Map<String, Object> aggregations;

    @Getter
    @Builder
    public static class SearchResultItem {
        private String docType;
        private Long bizId;
        private String title;
        private String subtitle;
        private String summary;
        private String coverUrl;
        private Double score;
        private Long price;
        private List<String> tags;
        private Map<String, List<String>> highlight;
    }
}
""")

add_main("domain/model/SearchSuggestion.java", """
package com.novaplay.module.search.domain.model;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SearchSuggestion {
    private String text;
    private String type;
    private double score;
    private String highlight;
}
""")

add_main("domain/model/SearchStatistics.java", """
package com.novaplay.module.search.domain.model;

import lombok.Builder;
import lombok.Getter;
import java.math.BigDecimal;

@Getter
@Builder
public class SearchStatistics {
    private String dimension;
    private String key;
    private long searchCount;
    private long clickCount;
    private BigDecimal ctr;
}
""")

add_main("domain/model/SearchOutboxEvent.java", """
package com.novaplay.module.search.domain.model;

import com.novaplay.module.search.domain.enums.OutboxStatus;
import lombok.Builder;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
@Builder
public class SearchOutboxEvent {
    private Long id;
    private String eventId;
    private String eventType;
    private String routingKey;
    private String payloadJson;
    private OutboxStatus status;
    private int retryCount;
    private LocalDateTime nextRetryAt;
    private LocalDateTime sentAt;
    private String errorMessage;

    public void markSent(LocalDateTime now) {
        status = OutboxStatus.SENT;
        sentAt = now;
        errorMessage = null;
    }

    public void markFailed(String message, LocalDateTime nextRetry) {
        status = OutboxStatus.FAILED;
        retryCount++;
        errorMessage = message;
        nextRetryAt = nextRetry;
    }

    public void resetPending(LocalDateTime nextRetry) {
        status = OutboxStatus.PENDING;
        nextRetryAt = nextRetry;
    }
}
""")

# ==================== DOMAIN EVENTS ====================
def domain_event(name: str, fields: list[tuple[str, str]], agg_field: str) -> None:
    ctor_params = ", ".join(f"{t} {n}" for t, n in fields)
    assignments = "\n".join(f"        this.{n} = {n};" for _, n in fields)
    field_lines = "\n".join(f"    private final {t} {n};" for t, n in fields)
    add_main(f"domain/event/{name}.java", f"""
package com.novaplay.module.search.domain.event;

import com.novaplay.common.event.AbstractDomainEvent;
import lombok.Getter;

@Getter
public class {name} extends AbstractDomainEvent {{
{field_lines}

    public {name}({ctor_params}) {{
{assignments}
    }}

    @Override public String getAggregateId() {{ return String.valueOf({agg_field}); }}
    @Override public String getAggregateType() {{ return "Search"; }}
}}
""")

domain_event("HotKeywordUpdatedEvent", [("String", "keyword"), ("String", "searchType")], "keyword")
domain_event("SearchStatisticsChangedEvent",
             [("String", "dimension"), ("String", "key"), ("long", "searchCount"), ("long", "clickCount")], "key")
domain_event("SuggestUpdatedEvent", [("String", "prefix"), ("int", "count")], "prefix")

# Import remaining generation from inline continuation
exec(open(Path(__file__).with_name("_generate_search_biz_rest.py"), encoding="utf-8").read())
