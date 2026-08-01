package com.novaplay.module.operation.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.module.operation.api.dto.*;
import com.novaplay.module.operation.api.event.OperationEventTopics;
import com.novaplay.module.operation.domain.event.HomeConfigurationPublishedEvent;
import com.novaplay.module.operation.domain.gateway.OperationCacheGateway;
import com.novaplay.module.operation.domain.model.HomeConfiguration;
import com.novaplay.module.operation.domain.model.HomeConfigurationFactory;
import com.novaplay.module.operation.domain.model.HomeModule;
import com.novaplay.module.operation.domain.repository.HomeConfigurationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class HomeConfigurationApplicationService {
    private final HomeConfigurationRepository homeConfigurationRepository;
    private final OperationCacheGateway cacheGateway;
    private final OutboxApplicationService outboxService;
    private final DomainEventPublisher eventPublisher;
    private final Clock clock;

    @Transactional(rollbackFor = Exception.class)
    public Long publish(PublishHomeConfigurationCommand command) {
        homeConfigurationRepository.unpublishChannel(command.getChannel());
        HomeConfiguration config = HomeConfigurationFactory.createDraft(command.getChannel(), command.getConfigName());
        config = HomeConfiguration.builder()
                .channel(command.getChannel()).configName(command.getConfigName())
                .status(com.novaplay.module.operation.domain.enums.HomeConfigStatus.DRAFT)
                .tabConfigJson(command.getTabConfigJson()).feedConfigJson(command.getFeedConfigJson())
                .decorationJson(command.getDecorationJson()).deleted(false)
                .modules(command.getModules() == null ? List.of() : command.getModules().stream()
                        .map(m -> HomeModule.builder().moduleCode(m.getModuleCode()).moduleType(m.getModuleType())
                                .title(m.getTitle()).sortOrder(m.getSortOrder() == null ? 0 : m.getSortOrder())
                                .visible(m.getVisible() == null || m.getVisible()).moduleJson(m.getModuleJson()).build())
                        .collect(Collectors.toList()))
                .build();
        config.publish(LocalDateTime.now(clock));
        config = homeConfigurationRepository.save(config);
        eventPublisher.publish(new HomeConfigurationPublishedEvent(config.getChannel(), config.getId()));
        Map<String, Object> payload = new HashMap<>();
        payload.put("channel", config.getChannel());
        outboxService.enqueue("HomeConfigurationChanged", OperationEventTopics.HOME_CHANGED, payload);
        cacheGateway.evictHome(config.getChannel());
        return config.getId();
    }
}
