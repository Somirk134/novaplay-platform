package com.novaplay.module.social.infrastructure.persistence.repository;

import com.novaplay.module.social.domain.enums.OutboxStatus;
import com.novaplay.module.social.domain.model.SocialOutboxEvent;
import com.novaplay.module.social.infrastructure.persistence.dataobject.SocialOutboxEventDO;
import com.novaplay.module.social.infrastructure.persistence.mapper.SocialOutboxEventMapper;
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

    @Mock private SocialOutboxEventMapper mapper;
    @InjectMocks private OutboxRepositoryImpl repository;

    @Test void outboxOps() {
        SocialOutboxEvent event = SocialOutboxEvent.builder().eventId("e2").eventType("PostCreated")
                .routingKey("social.post.created").payloadJson("{}").status(OutboxStatus.PENDING)
                .retryCount(0).nextRetryAt(LocalDateTime.now()).build();
        when(mapper.insert(any(SocialOutboxEventDO.class))).thenAnswer(inv -> {
            SocialOutboxEventDO d = inv.getArgument(0);
            d.setId(2L);
            return 1;
        });
        assertThat(repository.save(event).getId()).isEqualTo(2L);
        repository.update(event);
        verify(mapper).updateById(any(SocialOutboxEventDO.class));

        SocialOutboxEventDO row = new SocialOutboxEventDO();
        row.setId(1L); row.setEventId("e1"); row.setEventType("PostCreated");
        row.setRoutingKey("social.post.created"); row.setPayloadJson("{}");
        row.setStatus(OutboxStatus.PENDING.name()); row.setRetryCount(0);
        when(mapper.selectList(any())).thenReturn(List.of(row));
        assertThat(repository.findPending(LocalDateTime.now(), 10)).hasSize(1);
    }
}
