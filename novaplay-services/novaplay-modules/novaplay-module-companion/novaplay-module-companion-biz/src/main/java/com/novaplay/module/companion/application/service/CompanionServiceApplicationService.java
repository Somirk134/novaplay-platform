package com.novaplay.module.companion.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.common.id.IdService;
import com.novaplay.module.companion.application.command.UpdatePricesCommand;
import com.novaplay.module.companion.application.command.UpdateServicesCommand;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import com.novaplay.module.companion.domain.enums.PricingType;
import com.novaplay.module.companion.domain.event.CompanionPriceChangedEvent;
import com.novaplay.module.companion.domain.event.CompanionServiceChangedEvent;
import com.novaplay.module.companion.domain.gateway.CompanionCacheGateway;
import com.novaplay.module.companion.domain.model.CompanionService;
import com.novaplay.module.companion.domain.model.ServicePrice;
import com.novaplay.module.companion.domain.repository.CompanionRepository;
import com.novaplay.module.companion.domain.repository.CompanionServiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CompanionServiceApplicationService {

    private static final String SERVICE_NO_PREFIX = "S";

    private final CompanionRepository companionRepository;
    private final CompanionServiceRepository serviceRepository;
    private final CompanionCacheGateway cacheGateway;
    private final DomainEventPublisher eventPublisher;
    private final IdService idService;
    private final Clock clock;

    @Transactional(rollbackFor = Exception.class)
    public void updateServices(UpdateServicesCommand cmd) {
        companionRepository.findById(cmd.getCompanionId())
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.COMPANION_NOT_FOUND));
        if (cmd.getServices() == null) {
            return;
        }
        for (UpdateServicesCommand.ServiceItem item : cmd.getServices()) {
            if (item.getServiceId() == null) {
                String serviceNo = SERVICE_NO_PREFIX + idService.nextIdStr();
                CompanionService service = CompanionService.create(
                        cmd.getCompanionId(), item.getCompanionGameId(), item.getGameId(),
                        serviceNo, item.getServiceTitle());
                if (item.getServiceDesc() != null || item.getCoverUrl() != null) {
                    service.updateInfo(item.getServiceTitle(), item.getServiceDesc(), item.getCoverUrl());
                }
                service = serviceRepository.save(service);
                eventPublisher.publish(new CompanionServiceChangedEvent(service.getId(), cmd.getCompanionId()));
            } else {
                CompanionService service = serviceRepository.findById(item.getServiceId())
                        .orElseThrow(() -> new BusinessException(CompanionErrorCode.SERVICE_NOT_FOUND));
                service.updateInfo(item.getServiceTitle(), item.getServiceDesc(), item.getCoverUrl());
                serviceRepository.update(service);
                eventPublisher.publish(new CompanionServiceChangedEvent(service.getId(), cmd.getCompanionId()));
                cacheGateway.evictPrice(service.getId());
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void updatePrices(UpdatePricesCommand cmd) {
        companionRepository.findById(cmd.getCompanionId())
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.COMPANION_NOT_FOUND));
        CompanionService service = serviceRepository.findById(cmd.getServiceId())
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.SERVICE_NOT_FOUND));
        if (!service.getCompanionId().equals(cmd.getCompanionId())) {
            throw new BusinessException(CompanionErrorCode.SERVICE_NOT_FOUND);
        }
        if (cmd.getPrices() != null) {
            for (UpdatePricesCommand.PriceItem item : cmd.getPrices()) {
                PricingType type = PricingType.valueOf(item.getPricingType());
                ServicePrice price = ServicePrice.create(
                        service.getId(), cmd.getCompanionId(), type,
                        item.getUnitPrice() == null ? 0L : item.getUnitPrice(),
                        item.getPricingLabel());
                if (item.getPackagePrice() != null) {
                    price = ServicePrice.builder()
                            .serviceId(price.getServiceId())
                            .companionId(price.getCompanionId())
                            .pricingType(price.getPricingType())
                            .pricingLabel(price.getPricingLabel())
                            .unitPrice(price.getUnitPrice())
                            .packagePrice(item.getPackagePrice())
                            .minQuantity(item.getMinQuantity() == null ? 1 : item.getMinQuantity())
                            .maxQuantity(item.getMaxQuantity())
                            .periodMinutes(item.getPeriodMinutes())
                            .defaultPrice(Boolean.TRUE.equals(item.getDefaultPrice()))
                            .status(price.getStatus())
                            .build();
                }
                service.addPrice(price);
            }
        }
        serviceRepository.update(service);
        eventPublisher.publish(new CompanionPriceChangedEvent(service.getId(), cmd.getCompanionId()));
        cacheGateway.evictPrice(service.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void enableService(Long companionId, Long serviceId) {
        CompanionService service = loadService(companionId, serviceId);
        service.publish(LocalDateTime.now(clock));
        serviceRepository.update(service);
        eventPublisher.publish(new CompanionServiceChangedEvent(service.getId(), companionId));
    }

    @Transactional(rollbackFor = Exception.class)
    public void disableService(Long companionId, Long serviceId) {
        CompanionService service = loadService(companionId, serviceId);
        service.unpublish(LocalDateTime.now(clock));
        serviceRepository.update(service);
        eventPublisher.publish(new CompanionServiceChangedEvent(service.getId(), companionId));
    }

    private CompanionService loadService(Long companionId, Long serviceId) {
        CompanionService service = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.SERVICE_NOT_FOUND));
        if (!service.getCompanionId().equals(companionId)) {
            throw new BusinessException(CompanionErrorCode.SERVICE_NOT_FOUND);
        }
        return service;
    }
}
