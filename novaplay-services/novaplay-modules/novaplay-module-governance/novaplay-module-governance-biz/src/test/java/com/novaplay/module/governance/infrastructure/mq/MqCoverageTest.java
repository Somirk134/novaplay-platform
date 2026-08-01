package com.novaplay.module.governance.infrastructure.mq;

import com.novaplay.common.event.EventEnvelope;
import com.novaplay.common.mq.MqPublisher;
import com.novaplay.module.governance.application.service.ReviewStatisticsApplicationService;
import com.novaplay.module.governance.domain.enums.GovOutboxStatus;
import com.novaplay.module.governance.domain.event.*;
import com.novaplay.module.governance.domain.model.GovOutboxEvent;
import com.novaplay.module.governance.domain.repository.OutboxRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MqCoverageTest {
    @Mock ObjectProvider<MqPublisher> mqPublisherProvider;
    @Mock MqPublisher mqPublisher;
    @Mock OutboxRepository outboxRepository;
    @Mock ReviewStatisticsApplicationService statisticsService;
    @Mock ReportOutboxRelay reportOutboxRelay;

    @Test void reviewEventRelayAll() {
        when(mqPublisherProvider.getIfAvailable()).thenReturn(mqPublisher);
        ReviewEventRelay relay = new ReviewEventRelay(mqPublisherProvider);
        relay.on(new ReviewCreatedEvent(1L, 2L, 3L, 4L, "PENDING"));
        relay.on(new ReviewUpdatedEvent(1L, "APPEND"));
        relay.on(new ReviewDeletedEvent(1L, "r", 2L));
        relay.on(new ReviewLikedEvent(1L, 2L, true, 1));
        relay.on(new ReviewReportedEvent(1L, 2L, 3L, "FRAUD"));
        relay.on(new ReviewApprovedEvent(1L, 2L, BigDecimal.ONE));
        relay.on(new ReviewRejectedEvent(1L, "bad"));
        relay.on(new ReviewRepliedEvent(1L, 2L, "COMPANION", 3L));
        relay.on(new ReviewStatisticsChangedEvent("COMPANION", 1L, BigDecimal.ONE, 1L));
        when(mqPublisherProvider.getIfAvailable()).thenReturn(null);
        relay.on(new ReviewCreatedEvent(1L, 2L, 3L, 4L, "PENDING"));
        when(mqPublisherProvider.getIfAvailable()).thenReturn(mqPublisher);
        doThrow(new RuntimeException("x")).when(mqPublisher).publishDomainEvent(anyString(), any());
        relay.on(new ReviewCreatedEvent(1L, 2L, 3L, 4L, "PENDING"));
    }

    @Test void reportSchedulerAndStatsConsumer() {
        ReportOutboxScheduler scheduler = new ReportOutboxScheduler(outboxRepository, reportOutboxRelay);
        when(outboxRepository.findPending(any(), eq(50))).thenReturn(List.of(
                GovOutboxEvent.builder().eventId("e1").status(GovOutboxStatus.PENDING).retryCount(0).build(),
                GovOutboxEvent.builder().eventId("e2").status(GovOutboxStatus.PENDING).retryCount(3).build()
        ));
        scheduler.poll();
        verify(reportOutboxRelay, times(1)).relay(any());
        verify(outboxRepository, times(1)).update(any());

        ReviewStatisticsConsumer consumer = new ReviewStatisticsConsumer(statisticsService);
        EventEnvelope<ReviewStatisticsConsumer.Payload> empty = EventEnvelope.of("T", null);
        consumer.handleEvent(empty);
        ReviewStatisticsConsumer.Payload p = new ReviewStatisticsConsumer.Payload();
        consumer.handleEvent(EventEnvelope.of("T", p));
        p.setReviewId(1L); p.setCompanionId(2L); p.setStudioId(3L);
        consumer.handleEvent(EventEnvelope.of("APPROVED", p));
        verify(statisticsService).recalculate(1L, 2L, 3L, "APPROVED");
    }

    @Test void reportRelayDeadAndDlq() {
        ReportOutboxRelay relay = new ReportOutboxRelay(mqPublisherProvider);
        GovOutboxEvent dead = GovOutboxEvent.builder().eventId("d").status(GovOutboxStatus.DEAD).retryCount(3).build();
        assertFalse(relay.relay(dead));
        when(mqPublisherProvider.getIfAvailable()).thenReturn(mqPublisher);
        doThrow(new RuntimeException("mq")).when(mqPublisher).publishDomainEvent(anyString(), any());
        GovOutboxEvent e = GovOutboxEvent.builder().eventId("e").eventType("T").routingKey("rk")
                .payloadJson("{}").status(GovOutboxStatus.PENDING).retryCount(2).build();
        assertFalse(relay.relay(e));
        assertEquals(GovOutboxStatus.DEAD, e.getStatus());
        assertTrue(e.getLastError().contains("DLQ"));
    }
}
