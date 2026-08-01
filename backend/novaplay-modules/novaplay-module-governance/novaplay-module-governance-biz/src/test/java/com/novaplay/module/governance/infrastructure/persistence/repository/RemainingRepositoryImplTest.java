package com.novaplay.module.governance.infrastructure.persistence.repository;

import com.novaplay.module.governance.domain.enums.*;
import com.novaplay.module.governance.domain.model.*;
import com.novaplay.module.governance.infrastructure.persistence.dataobject.*;
import com.novaplay.module.governance.infrastructure.persistence.mapper.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RemainingRepositoryImplTest {
    @Mock GovReportMapper reportMapper;
    @Mock GovReportEvidenceMapper evidenceMapper;
    @Mock GovOutboxEventMapper outboxMapper;
    @InjectMocks ReportRepositoryImpl reportRepository;

    OutboxRepositoryImpl outboxRepository;

    @BeforeEach void init() {
        outboxRepository = new OutboxRepositoryImpl(outboxMapper);
    }

    @Test void reportRepositoryRemaining() {
        GovReportDO row = new GovReportDO();
        row.setId(1L); row.setReporterId(10L); row.setTargetType("POST"); row.setTargetId(1L);
        row.setReportType("FRAUD"); row.setStatus("PENDING"); row.setCreateTime(LocalDateTime.now());
        when(reportMapper.selectOne(any())).thenReturn(row);
        when(evidenceMapper.selectList(any())).thenReturn(List.of());
        assertTrue(reportRepository.findByReporterAndTarget(10L, "POST", 1L).isPresent());
        assertTrue(reportRepository.findActiveByReporterAndTarget(10L, "POST", 1L).isPresent());
        when(reportMapper.selectOne(any())).thenReturn(null);
        assertTrue(reportRepository.findByReporterAndTarget(10L, "POST", 1L).isEmpty());
        assertTrue(reportRepository.findActiveByReporterAndTarget(10L, "POST", 1L).isEmpty());

        Report report = Report.builder().id(1L).reporterId(10L).targetType(ReportTargetType.POST).targetId(1L)
                .reportType(ReportType.FRAUD).status(ReportStatus.IN_REVIEW).evidences(List.of()).build();
        when(reportMapper.selectById(1L)).thenReturn(row);
        when(evidenceMapper.selectList(any())).thenReturn(List.of());
        reportRepository.update(report, List.of(GovOutboxEvent.builder().eventId("e").eventType("T")
                .routingKey("rk").payloadJson("{}").aggregateType("REPORT").aggregateId(1L)
                .status(GovOutboxStatus.PENDING).retryCount(0).build()));
        verify(outboxMapper).insert(any(GovOutboxEventDO.class));
        reportRepository.saveOutboxEvents(null);
        reportRepository.saveOutboxEvents(List.of());
        reportRepository.softDelete(1L);
        verify(reportMapper).deleteById(1L);

        when(reportMapper.selectCount(any())).thenReturn(1L, 2L, 3L, 4L);
        when(reportMapper.selectOne(any())).thenReturn(row);
        var stats = reportRepository.countByTarget("POST", 1L);
        assertEquals(1L, stats.pendingCount());
        when(reportMapper.selectCount(any())).thenReturn(0L, 0L, 0L, 0L);
        when(reportMapper.selectOne(any())).thenReturn(null);
        assertNull(reportRepository.countByTarget("POST", 1L).lastReportedAt());
    }

    @Test void outboxRepository() {
        when(outboxMapper.insert(any(GovOutboxEventDO.class))).thenAnswer(inv -> {
            GovOutboxEventDO d = inv.getArgument(0); d.setId(9L); return 1;
        });
        GovOutboxEvent saved = outboxRepository.save(GovOutboxEvent.builder().eventId("e").eventType("T")
                .routingKey("rk").payloadJson("{}").aggregateType("REPORT").aggregateId(1L)
                .status(GovOutboxStatus.PENDING).retryCount(0).build());
        assertEquals(9L, saved.getId());
        outboxRepository.update(GovOutboxEvent.builder().id(9L).eventId("e").eventType("T")
                .routingKey("rk").payloadJson("{}").aggregateType("REPORT").aggregateId(1L)
                .status(GovOutboxStatus.SENT).retryCount(0).build());
        GovOutboxEventDO od = new GovOutboxEventDO();
        od.setId(1L); od.setEventId("e"); od.setEventType("T"); od.setRoutingKey("rk"); od.setPayloadJson("{}");
        od.setAggregateType("REPORT"); od.setAggregateId(1L); od.setStatus("PENDING"); od.setRetryCount(0);
        when(outboxMapper.selectList(any())).thenReturn(List.of(od));
        assertEquals(1, outboxRepository.findPending(LocalDateTime.now(), 10).size());
    }
}
