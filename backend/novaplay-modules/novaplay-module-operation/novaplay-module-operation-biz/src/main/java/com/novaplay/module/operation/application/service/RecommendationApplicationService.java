package com.novaplay.module.operation.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.module.operation.api.dto.*;
import com.novaplay.module.operation.api.event.OperationEventTopics;
import com.novaplay.module.operation.domain.event.RecommendationSlotChangedEvent;
import com.novaplay.module.operation.domain.gateway.OperationCacheGateway;
import com.novaplay.module.operation.domain.model.*;
import com.novaplay.module.operation.domain.model.vo.TargetRef;
import com.novaplay.module.operation.domain.model.vo.TimeWindow;
import com.novaplay.module.operation.domain.repository.RecommendationSlotRepository;
import com.novaplay.module.operation.domain.service.RecommendationSlotDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class RecommendationApplicationService {
    private final RecommendationSlotRepository slotRepository;
    private final RecommendationSlotDomainService slotDomainService;
    private final OperationCacheGateway cacheGateway;
    private final OutboxApplicationService outboxService;
    private final DomainEventPublisher eventPublisher;

    @Transactional(rollbackFor = Exception.class)
    public void upsertItems(UpsertRecommendItemsCommand command) {
        RecommendationSlot slot = slotRepository.findBySlotCode(command.getSlotCode())
                .orElseGet(() -> slotRepository.save(
                        RecommendationSlotFactory.create(command.getSlotCode(), command.getSlotCode())));
        List<RecommendItem> items = new ArrayList<>();
        if (command.getItems() != null) {
            for (RecommendItemUpsertDTO dto : command.getItems()) {
                TimeWindow tw = dto.getTimeWindow() == null ? null :
                        TimeWindow.of(dto.getTimeWindow().getStartAt(), dto.getTimeWindow().getEndAt());
                items.add(RecommendItem.builder()
                        .slotId(slot.getId())
                        .targetRef(TargetRef.builder().targetType(dto.getTargetType()).targetId(dto.getTargetId()).build())
                        .title(dto.getTitle()).coverUrl(dto.getCoverUrl())
                        .sortOrder(dto.getSortOrder() == null ? 0 : dto.getSortOrder())
                        .timeWindow(tw).status(dto.getStatus()).build());
            }
        }
        slot.replaceItems(items);
        slotRepository.update(slot);
        eventPublisher.publish(new RecommendationSlotChangedEvent(slot.getSlotCode()));
        Map<String, Object> payload = new HashMap<>();
        payload.put("slotCode", slot.getSlotCode());
        outboxService.enqueue("RecommendationChanged", OperationEventTopics.RECOMMENDATION_CHANGED, payload);
        cacheGateway.evictRecommend(slot.getSlotCode());
    }
}
