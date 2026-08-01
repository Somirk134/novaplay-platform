package com.novaplay.framework.es.provider;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch.core.DeleteResponse;
import co.elastic.clients.elasticsearch.core.UpdateResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import com.novaplay.framework.es.core.BulkProcessor;
import com.novaplay.framework.es.core.IndexManager;
import com.novaplay.framework.es.dto.BulkIndexRequest;
import com.novaplay.framework.es.dto.DeleteRequest;
import com.novaplay.framework.es.dto.SearchHit;
import com.novaplay.framework.es.dto.SearchItem;
import com.novaplay.framework.es.dto.SearchRequest;
import com.novaplay.framework.es.dto.SearchResponse;
import com.novaplay.framework.es.dto.SuggestRequest;
import com.novaplay.framework.es.dto.SuggestResponse;
import com.novaplay.framework.es.dto.UpdateRequest;
import com.novaplay.framework.es.exception.SearchException;
import com.novaplay.framework.es.spi.SearchProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Default Elasticsearch implementation of {@link SearchProvider}.
 */
@RequiredArgsConstructor
public class ElasticSearchProvider implements SearchProvider {

    private final ElasticsearchClient client;
    private final IndexManager indexManager;
    private final BulkProcessor bulkProcessor;

    @Override
    public SearchResponse search(SearchRequest request) {
        try {
            co.elastic.clients.elasticsearch.core.SearchResponse<Map> esResponse = client.search(searchBuilder -> {
                searchBuilder.index(request.getIndex())
                        .from(request.getOffset())
                        .size(request.getPageSize())
                        .query(buildSearchQuery(request));

                if (!CollectionUtils.isEmpty(request.getHighlightFields())) {
                    searchBuilder.highlight(highlightBuilder -> {
                        for (String field : request.getHighlightFields()) {
                            highlightBuilder.fields(field, fieldBuilder -> fieldBuilder);
                        }
                        return highlightBuilder;
                    });
                }
                if (StringUtils.hasText(request.getRouting())) {
                    searchBuilder.routing(request.getRouting());
                }
                return searchBuilder;
            }, Map.class);

            List<SearchHit> hits = new ArrayList<>();
            List<SearchItem> items = new ArrayList<>();
            for (Hit<Map> hit : esResponse.hits().hits()) {
                Map<String, Object> source = hit.source() != null ? hit.source() : Collections.emptyMap();
                Map<String, List<String>> highlight = mapHighlights(hit.highlight());

                hits.add(SearchHit.builder()
                        .id(hit.id())
                        .index(hit.index())
                        .score(hit.score())
                        .source(source)
                        .highlight(highlight)
                        .build());

                items.add(SearchItem.builder()
                        .id(hit.id())
                        .type(resolveType(source))
                        .title(resolveTitle(source))
                        .score(hit.score())
                        .source(source)
                        .highlight(highlight)
                        .build());
            }

            return SearchResponse.builder()
                    .hits(hits)
                    .items(items)
                    .total(esResponse.hits().total() != null ? esResponse.hits().total().value() : 0)
                    .took(esResponse.took())
                    .highlights(Collections.emptyMap())
                    .aggregations(Collections.emptyMap())
                    .build();
        } catch (IOException exception) {
            throw new SearchException("Search failed on index: " + request.getIndex(), exception);
        }
    }

    @Override
    public SuggestResponse suggest(SuggestRequest request) {
        SearchRequest searchRequest = SearchRequest.builder()
                .index(request.getIndex())
                .keyword(request.getText())
                .searchTypes(request.getSearchTypes())
                .pageNum(1)
                .pageSize(request.getSize())
                .build();
        SearchResponse searchResponse = search(searchRequest);
        return SuggestResponse.builder()
                .suggestions(searchResponse.getItems())
                .build();
    }

    @Override
    public void bulkIndex(BulkIndexRequest request) {
        bulkProcessor.bulkIndex(request);
    }

    @Override
    public void delete(DeleteRequest request) {
        try {
            DeleteResponse response = client.delete(deleteBuilder -> {
                deleteBuilder.index(request.getIndex()).id(request.getId());
                if (StringUtils.hasText(request.getRouting())) {
                    deleteBuilder.routing(request.getRouting());
                }
                return deleteBuilder;
            });
            if (response.result() == null) {
                throw new SearchException("Delete failed on index: " + request.getIndex());
            }
        } catch (IOException exception) {
            throw new SearchException("Delete failed on index: " + request.getIndex(), exception);
        }
    }

    @Override
    public void update(UpdateRequest request) {
        try {
            UpdateResponse<Map> response = client.update(updateBuilder -> {
                updateBuilder.index(request.getIndex())
                        .id(request.getId())
                        .doc(request.getDocument());
                if (request.isUpsert()) {
                    updateBuilder.docAsUpsert(true);
                }
                if (StringUtils.hasText(request.getRouting())) {
                    updateBuilder.routing(request.getRouting());
                }
                return updateBuilder;
            }, Map.class);
            if (response.result() == null) {
                throw new SearchException("Update failed on index: " + request.getIndex());
            }
        } catch (IOException exception) {
            throw new SearchException("Update failed on index: " + request.getIndex(), exception);
        }
    }

    @Override
    public boolean indexExists(String indexName) {
        return indexManager.indexExists(indexName);
    }

    private Query buildSearchQuery(SearchRequest request) {
        if (!StringUtils.hasText(request.getKeyword())) {
            return Query.of(queryBuilder -> queryBuilder.matchAll(matchAllBuilder -> matchAllBuilder));
        }
        return Query.of(queryBuilder -> queryBuilder.bool(boolBuilder -> {
            boolBuilder.must(mustBuilder -> mustBuilder.multiMatch(multiMatchBuilder -> multiMatchBuilder
                    .query(request.getKeyword())
                    .fields("*")));
            applyFilters(boolBuilder, request.getFilters());
            return boolBuilder;
        }));
    }

    private void applyFilters(
            co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery.Builder boolBuilder,
            Map<String, Object> filters) {
        if (CollectionUtils.isEmpty(filters)) {
            return;
        }
        filters.forEach((field, value) -> boolBuilder.filter(filterBuilder -> filterBuilder.term(termBuilder ->
                termBuilder.field(field).value(value.toString()))));
    }

    private Map<String, List<String>> mapHighlights(Map<String, List<String>> highlight) {
        if (highlight == null || highlight.isEmpty()) {
            return Collections.emptyMap();
        }
        return new HashMap<>(highlight);
    }

    private String resolveType(Map<String, Object> source) {
        Object type = source.get("type");
        if (type == null) {
            type = source.get("docType");
        }
        return type != null ? String.valueOf(type) : "";
    }

    private String resolveTitle(Map<String, Object> source) {
        Object title = source.get("title");
        if (title == null) {
            title = source.get("name");
        }
        return title != null ? String.valueOf(title) : "";
    }
}
