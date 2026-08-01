package com.novaplay.module.search.application.service;

import com.novaplay.framework.es.dto.BulkIndexRequest;
import com.novaplay.framework.es.spi.SearchProvider;
import com.novaplay.module.search.domain.gateway.CompanionIndexGateway;
import com.novaplay.module.search.domain.gateway.SearchCacheGateway;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class SearchIndexApplicationService {
    private final SearchProvider searchProvider;
    private final CompanionIndexGateway companionIndexGateway;
    private final SearchCacheGateway cacheGateway;

    public void handleIndexEvent(String eventType, Long bizId, String eventId) {
        log.info("Handling index event: type={}, bizId={}, eventId={}", eventType, bizId, eventId);
        if (bizId == null || eventType == null) {
            return;
        }
        String type = eventType.toLowerCase();
        if (type.contains("game")) {
            if (type.contains("disabled")) {
                markDisabled("game_index", bizId);
            } else {
                upsertMinimal("game_index", bizId, "GAME");
            }
        } else if (type.contains("companion")) {
            if (type.contains("banned")) {
                markDisabled("companion_index", bizId);
            } else if (type.contains("online") || type.contains("price")) {
                partialUpdate("companion_index", bizId, type);
            } else {
                companionIndexGateway.fetchCompanion(bizId).ifPresent(doc -> upsert("companion_index", doc));
            }
        } else if (type.contains("service")) {
            if (type.contains("unpublished")) {
                deleteIndex("service_index", bizId);
            } else {
                companionIndexGateway.fetchService(bizId).ifPresent(doc -> upsert("service_index", doc));
            }
        } else if (type.contains("studio")) {
            if (type.contains("disabled")) {
                markDisabled("studio_index", bizId);
            } else {
                upsertMinimal("studio_index", bizId, "STUDIO");
            }
        } else if (type.contains("review") || type.contains("governance")) {
            if (type.contains("deleted")) {
                deleteIndex("review_index", bizId);
            } else {
                upsertMinimal("review_index", bizId, "REVIEW");
            }
        } else if (type.contains("order") && type.contains("completed")) {
            partialUpdate("companion_index", bizId, "order.completed");
        }
        cacheGateway.evictSearchCache("*");
    }

    private void upsertMinimal(String index, Long bizId, String docType) {
        upsert(index, Map.of("bizId", bizId, "docType", docType));
    }

    private void markDisabled(String index, Long bizId) {
        upsert(index, Map.of("bizId", bizId, "status", "DISABLED"));
    }

    private void partialUpdate(String index, Long bizId, String eventType) {
        upsert(index, Map.of("bizId", bizId, "lastEvent", eventType));
    }

    private void deleteIndex(String index, Long bizId) {
        searchProvider.bulkIndex(BulkIndexRequest.builder()
                .index(index)
                .documents(List.of(BulkIndexRequest.BulkDocument.builder()
                        .id(String.valueOf(bizId))
                        .source(Map.of("bizId", bizId, "deleted", true))
                        .build()))
                .build());
    }

    private void upsert(String index, Map<String, Object> doc) {
        Object bizId = doc.get("bizId");
        BulkIndexRequest.BulkDocument document = BulkIndexRequest.BulkDocument.builder()
                .id(bizId == null ? null : String.valueOf(bizId))
                .source(doc)
                .build();
        BulkIndexRequest request = BulkIndexRequest.builder()
                .index(index)
                .documents(List.of(document))
                .build();
        searchProvider.bulkIndex(request);
    }
}
