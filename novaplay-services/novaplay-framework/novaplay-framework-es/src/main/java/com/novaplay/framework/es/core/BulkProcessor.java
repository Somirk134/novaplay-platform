package com.novaplay.framework.es.core;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.BulkRequest;
import co.elastic.clients.elasticsearch.core.BulkResponse;
import com.novaplay.framework.es.dto.BulkIndexRequest;
import com.novaplay.framework.es.exception.SearchException;
import com.novaplay.framework.es.properties.EsProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Bulk write helper with flush strategy and buffered enqueue support.
 */
@Slf4j
public class BulkProcessor implements AutoCloseable {

    private final ElasticsearchClient client;
    private final int bulkSize;
    private final Duration flushInterval;
    private final Object lock = new Object();
    private final List<PendingDocument> buffer = new ArrayList<>();
    private final ScheduledExecutorService scheduler;

    public BulkProcessor(ElasticsearchClient client, EsProperties properties) {
        this.client = client;
        this.bulkSize = properties.getBulkSize();
        this.flushInterval = properties.getBulkFlushInterval();
        this.scheduler = Executors.newSingleThreadScheduledExecutor(thread -> {
            Thread worker = new Thread(thread, "es-bulk-flush");
            worker.setDaemon(true);
            return worker;
        });
        long intervalMillis = Math.max(flushInterval.toMillis(), 1L);
        this.scheduler.scheduleAtFixedRate(this::flushSafely, intervalMillis, intervalMillis, TimeUnit.MILLISECONDS);
    }

    public void enqueue(String index, BulkIndexRequest.BulkDocument document) {
        synchronized (lock) {
            buffer.add(new PendingDocument(index, document));
            if (buffer.size() >= bulkSize) {
                flush();
            }
        }
    }

    public void bulkIndex(BulkIndexRequest request) {
        if (request == null || CollectionUtils.isEmpty(request.getDocuments())) {
            return;
        }
        executeBulk(request.getIndex(), request.getDocuments());
    }

    public void flush() {
        List<PendingDocument> pendingDocuments;
        synchronized (lock) {
            if (buffer.isEmpty()) {
                return;
            }
            pendingDocuments = new ArrayList<>(buffer);
            buffer.clear();
        }
        pendingDocuments.stream()
                .collect(java.util.stream.Collectors.groupingBy(PendingDocument::index))
                .forEach((index, documents) -> executeBulk(index,
                        documents.stream().map(PendingDocument::document).toList()));
    }

    private void flushSafely() {
        try {
            flush();
        } catch (RuntimeException exception) {
            log.error("Scheduled bulk flush failed", exception);
        }
    }

    private void executeBulk(String index, List<BulkIndexRequest.BulkDocument> documents) {
        try {
            BulkRequest.Builder bulkBuilder = new BulkRequest.Builder();
            for (BulkIndexRequest.BulkDocument document : documents) {
                bulkBuilder.operations(operation -> operation.index(indexOperation -> {
                    indexOperation.index(index).id(document.getId()).document(document.getSource());
                    if (document.getRouting() != null) {
                        indexOperation.routing(document.getRouting());
                    }
                    return indexOperation;
                }));
            }
            BulkResponse response = client.bulk(bulkBuilder.build());
            if (response.errors()) {
                throw new SearchException("Bulk index completed with errors on index: " + index);
            }
        } catch (IOException exception) {
            throw new SearchException("Bulk index failed on index: " + index, exception);
        }
    }

    @Override
    public void close() {
        flushSafely();
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            scheduler.shutdownNow();
        }
    }

    private record PendingDocument(String index, BulkIndexRequest.BulkDocument document) {
    }
}
