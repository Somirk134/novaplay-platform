package com.novaplay.module.operation.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.module.operation.api.dto.*;
import com.novaplay.module.operation.api.event.OperationEventTopics;
import com.novaplay.module.operation.domain.event.*;
import com.novaplay.module.operation.domain.gateway.OperationCacheGateway;
import com.novaplay.module.operation.domain.model.Banner;
import com.novaplay.module.operation.domain.model.BannerFactory;
import com.novaplay.module.operation.domain.repository.BannerRepository;
import com.novaplay.module.operation.domain.service.BannerDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class BannerApplicationService {
    private final BannerRepository bannerRepository;
    private final BannerDomainService bannerDomainService;
    private final OperationCacheGateway cacheGateway;
    private final OutboxApplicationService outboxService;
    private final DomainEventPublisher eventPublisher;

    @Transactional(rollbackFor = Exception.class)
    public Long create(CreateBannerCommand command) {
        Banner banner = BannerFactory.create(command.getSlotCode(), command.getTitle(), command.getImageUrl(),
                command.getLink() == null ? "NONE" : command.getLink().getLinkType(),
                command.getLink() == null ? null : command.getLink().getLinkValue(),
                command.getTimeWindow().getStartAt(), command.getTimeWindow().getEndAt(),
                command.getSortOrder());
        banner = bannerRepository.save(banner);
        eventPublisher.publish(new BannerCreatedEvent(banner.getId(), banner.getSlotCode()));
        enqueueChanged(banner);
        cacheGateway.evictBanner(banner.getSlotCode());
        return banner.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(UpdateBannerCommand command) {
        Banner banner = bannerDomainService.require(command.getBannerId());
        banner.update(command.getTitle(), command.getImageUrl(), null, null, null);
        bannerRepository.update(banner);
        eventPublisher.publish(new BannerUpdatedEvent(banner.getId(), banner.getSlotCode()));
        enqueueChanged(banner);
        cacheGateway.evictBanner(banner.getSlotCode());
    }

    @Transactional(rollbackFor = Exception.class)
    public void publish(PublishBannerCommand command) {
        Banner banner = bannerDomainService.require(command.getBannerId());
        banner.publish();
        bannerRepository.update(banner);
        eventPublisher.publish(new BannerEnabledEvent(banner.getId(), banner.getSlotCode()));
        enqueueChanged(banner);
        cacheGateway.evictBanner(banner.getSlotCode());
    }

    @Transactional(rollbackFor = Exception.class)
    public void unpublish(UnpublishBannerCommand command) {
        Banner banner = bannerDomainService.require(command.getBannerId());
        banner.unpublish();
        bannerRepository.update(banner);
        eventPublisher.publish(new BannerDisabledEvent(banner.getId(), banner.getSlotCode()));
        enqueueChanged(banner);
        cacheGateway.evictBanner(banner.getSlotCode());
    }

    @Transactional(rollbackFor = Exception.class)
    public void reorder(ReorderBannerCommand command) {
        List<Banner> banners = bannerRepository.findBySlot(command.getSlotCode());
        for (int i = 0; i < command.getOrderedIds().size(); i++) {
            Long id = command.getOrderedIds().get(i);
            final int order = i;
            banners.stream().filter(b -> b.getId().equals(id)).findFirst().ifPresent(b -> {
                b.update(null, null, null, null, com.novaplay.module.operation.domain.model.vo.SortOrder.of(order));
                bannerRepository.update(b);
            });
        }
        cacheGateway.evictBanner(command.getSlotCode());
    }

    private void enqueueChanged(Banner banner) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("bannerId", banner.getId());
        payload.put("slotCode", banner.getSlotCode());
        payload.put("status", banner.getStatus().name());
        outboxService.enqueue("BannerChanged", OperationEventTopics.BANNER_CHANGED, payload);
    }
}
