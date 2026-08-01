package com.novaplay.module.marketing.infrastructure.persistence.repository;

import com.novaplay.module.marketing.domain.enums.OutboxStatus;
import com.novaplay.module.marketing.domain.model.MarketingOutboxEvent;
import com.novaplay.module.marketing.infrastructure.persistence.dataobject.MarketingOutboxEventDO;
import com.novaplay.module.marketing.infrastructure.persistence.mapper.MarketingOutboxEventMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OutboxRepositoryImplTest {

    @Mock private MarketingOutboxEventMapper mapper;
    @InjectMocks private OutboxRepositoryImpl repository;

    @Test void outboxOps() {
        MarketingOutboxEvent event = MarketingOutboxEvent.builder().eventId("e1").eventType("CouponClaimed")
                .routingKey("marketing.coupon.claimed").payload("{}").status(OutboxStatus.PENDING)
                .retryCount(0).nextRetryAt(LocalDateTime.now()).build();
        when(mapper.insert(any(MarketingOutboxEventDO.class))).thenAnswer(inv -> {
            MarketingOutboxEventDO d = inv.getArgument(0);
            d.setId(1L);
            return 1;
        });
        assertThat(repository.save(event).getId()).isEqualTo(1L);
        repository.update(event);
        verify(mapper).updateById(any(MarketingOutboxEventDO.class));

        MarketingOutboxEventDO row = new MarketingOutboxEventDO();
        row.setId(2L);
        row.setEventId("e2");
        row.setEventType("CouponClaimed");
        row.setRoutingKey("marketing.coupon.claimed");
        row.setPayload("{}");
        row.setStatus(OutboxStatus.PENDING.name());
        row.setRetryCount(0);
        when(mapper.selectList(any())).thenReturn(List.of(row));
        assertThat(repository.findPending(LocalDateTime.now(), 10)).hasSize(1);
    }
}
