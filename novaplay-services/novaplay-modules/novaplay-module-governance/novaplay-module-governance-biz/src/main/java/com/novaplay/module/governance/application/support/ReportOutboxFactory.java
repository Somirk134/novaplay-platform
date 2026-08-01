package com.novaplay.module.governance.application.support;

import cn.hutool.json.JSONUtil;
import com.novaplay.module.governance.api.event.ReportEventTopics;
import com.novaplay.module.governance.api.event.ReviewEventTopics;
import com.novaplay.module.governance.domain.enums.GovOutboxStatus;
import com.novaplay.module.governance.domain.enums.ReportTargetType;
import com.novaplay.module.governance.domain.model.GovOutboxEvent;
import com.novaplay.module.governance.domain.model.Report;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class ReportOutboxFactory {

    private ReportOutboxFactory() {
    }

    public static List<GovOutboxEvent> forCreated(Report report, LocalDateTime now) {
        List<GovOutboxEvent> events = new ArrayList<>();
        String eventId = UUID.randomUUID().toString();
        Map<String, Object> createdPayload = new HashMap<>();
        createdPayload.put("eventId", eventId);
        createdPayload.put("reportId", report.getId());
        createdPayload.put("targetType", report.getTargetType().name());
        createdPayload.put("targetId", report.getTargetId());
        createdPayload.put("reporterId", report.getReporterId());
        createdPayload.put("reportType", report.getReportType().name());
        createdPayload.put("timestamp", now.toString());
        events.add(build("ReportCreated", ReportEventTopics.CREATED, "REPORT", report.getId(),
                eventId, createdPayload));
        if (report.getTargetType() == ReportTargetType.REVIEW) {
            String legacyEventId = UUID.randomUUID().toString();
            Map<String, Object> legacyPayload = new HashMap<>();
            legacyPayload.put("eventId", legacyEventId);
            legacyPayload.put("reviewId", report.getTargetId());
            legacyPayload.put("reportId", report.getId());
            legacyPayload.put("reporterId", report.getReporterId());
            legacyPayload.put("reportType", report.getReportType().name());
            legacyPayload.put("timestamp", now.toString());
            events.add(build("ReviewReported", ReviewEventTopics.REPORTED, "REPORT", report.getId(),
                    legacyEventId, legacyPayload));
        }
        return events;
    }

    public static GovOutboxEvent forUpdated(Report report, Long operatorId, LocalDateTime now) {
        String eventId = UUID.randomUUID().toString();
        Map<String, Object> payload = new HashMap<>();
        payload.put("eventId", eventId);
        payload.put("reportId", report.getId());
        payload.put("status", report.getStatus().name());
        payload.put("operatorId", operatorId);
        payload.put("timestamp", now.toString());
        return build("ReportUpdated", ReportEventTopics.UPDATED, "REPORT", report.getId(), eventId, payload);
    }

    public static GovOutboxEvent forClosed(Report report, LocalDateTime now) {
        String eventId = UUID.randomUUID().toString();
        Map<String, Object> payload = new HashMap<>();
        payload.put("eventId", eventId);
        payload.put("reportId", report.getId());
        payload.put("result", report.getResult().name());
        payload.put("reason", report.getReason());
        payload.put("timestamp", now.toString());
        return build("ReportClosed", ReportEventTopics.CLOSED, "REPORT", report.getId(), eventId, payload);
    }

    private static GovOutboxEvent build(String eventType, String routingKey, String aggregateType,
                                        Long aggregateId, String eventId, Map<String, Object> payload) {
        return GovOutboxEvent.builder()
                .eventId(eventId)
                .eventType(eventType)
                .routingKey(routingKey)
                .payloadJson(JSONUtil.toJsonStr(payload))
                .aggregateType(aggregateType)
                .aggregateId(aggregateId)
                .status(GovOutboxStatus.PENDING)
                .retryCount(0)
                .nextRetryAt(now())
                .build();
    }

    private static LocalDateTime now() {
        return LocalDateTime.now();
    }
}
