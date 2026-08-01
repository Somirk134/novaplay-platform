package com.novaplay.module.social.application.service;

import com.novaplay.module.social.api.event.SocialEventTopics;
import com.novaplay.module.social.domain.model.SocialOutboxEvent;
import com.novaplay.module.social.domain.repository.OutboxRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OutboxApplicationServiceTest {

    @Mock private OutboxRepository outboxRepository;
    @InjectMocks private OutboxApplicationService service;

    @Test void enqueue() {
        when(outboxRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        service.enqueue("PostCreated", SocialEventTopics.POST_CREATED, Map.of("postId", 1L));
        ArgumentCaptor<SocialOutboxEvent> captor = ArgumentCaptor.forClass(SocialOutboxEvent.class);
        verify(outboxRepository).save(captor.capture());
        assertEquals("PostCreated", captor.getValue().getEventType());
        assertEquals(SocialEventTopics.POST_CREATED, captor.getValue().getRoutingKey());
        assertNotNull(captor.getValue().getEventId());
    }
}
