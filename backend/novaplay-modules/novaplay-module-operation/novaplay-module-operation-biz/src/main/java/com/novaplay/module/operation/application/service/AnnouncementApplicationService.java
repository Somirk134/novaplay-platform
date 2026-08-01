package com.novaplay.module.operation.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.module.operation.api.dto.*;
import com.novaplay.module.operation.api.event.OperationEventTopics;
import com.novaplay.module.operation.domain.event.*;
import com.novaplay.module.operation.domain.gateway.OperationCacheGateway;
import com.novaplay.module.operation.domain.model.Announcement;
import com.novaplay.module.operation.domain.model.AnnouncementFactory;
import com.novaplay.module.operation.domain.repository.AnnouncementRepository;
import com.novaplay.module.operation.domain.service.AnnouncementDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class AnnouncementApplicationService {
    private static final int PIN_MAX = 3;
    private final AnnouncementRepository announcementRepository;
    private final AnnouncementDomainService announcementDomainService;
    private final OperationCacheGateway cacheGateway;
    private final OutboxApplicationService outboxService;
    private final DomainEventPublisher eventPublisher;
    private final Clock clock;

    @Transactional(rollbackFor = Exception.class)
    public Long publish(PublishAnnouncementCommand command) {
        Announcement announcement = AnnouncementFactory.createDraft(
                command.getTitle(), command.getContent(), command.getCategory(), command.getCoverUrl());
        if (Boolean.TRUE.equals(command.getPinned())) {
            announcementDomainService.assertPinLimit(command.getCategory(), PIN_MAX);
            announcement.pin(true, 0);
        }
        announcement.publish(LocalDateTime.now(clock));
        announcement = announcementRepository.save(announcement);
        eventPublisher.publish(new AnnouncementPublishedEvent(announcement.getId(), announcement.getCategory()));
        enqueueChanged(announcement);
        evict(announcement.getCategory());
        return announcement.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void withdraw(WithdrawAnnouncementCommand command) {
        Announcement announcement = announcementDomainService.require(command.getAnnouncementId());
        announcement.withdraw(LocalDateTime.now(clock));
        announcementRepository.update(announcement);
        eventPublisher.publish(new AnnouncementWithdrawnEvent(announcement.getId()));
        enqueueChanged(announcement);
        evict(announcement.getCategory());
    }

    @Transactional(rollbackFor = Exception.class)
    public void pin(PinAnnouncementCommand command) {
        Announcement announcement = announcementDomainService.require(command.getAnnouncementId());
        if (Boolean.TRUE.equals(command.getPinned())) {
            announcementDomainService.assertPinLimit(announcement.getCategory(), PIN_MAX);
        }
        announcement.pin(Boolean.TRUE.equals(command.getPinned()), 0);
        announcementRepository.update(announcement);
        enqueueChanged(announcement);
        evict(announcement.getCategory());
    }

    @Transactional(rollbackFor = Exception.class)
    public void recordRead(RecordAnnouncementReadCommand command) {
        Announcement announcement = announcementDomainService.require(command.getAnnouncementId());
        if (!announcementRepository.existsRead(command.getAnnouncementId(), command.getUserId())) {
            announcementRepository.saveRead(command.getAnnouncementId(), command.getUserId());
            announcement.recordRead();
            announcementRepository.update(announcement);
            eventPublisher.publish(new AnnouncementReadEvent(announcement.getId(), command.getUserId()));
        }
    }

    private void enqueueChanged(Announcement announcement) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("announcementId", announcement.getId());
        payload.put("status", announcement.getStatus().name());
        payload.put("pinned", announcement.isPinned());
        outboxService.enqueue("AnnouncementChanged", OperationEventTopics.ANNOUNCEMENT_CHANGED, payload);
    }

    private void evict(String category) {
        cacheGateway.evictAnnouncement(category);
        cacheGateway.evictAnnouncement("ALL");
    }
}
