package com.novaplay.module.operation.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.api.dto.*;
import com.novaplay.module.operation.api.event.OperationEventTopics;
import com.novaplay.module.operation.domain.enums.OperationErrorCode;
import com.novaplay.module.operation.domain.event.AppVersionChangedEvent;
import com.novaplay.module.operation.domain.gateway.OperationCacheGateway;
import com.novaplay.module.operation.domain.model.AppVersion;
import com.novaplay.module.operation.domain.model.AppVersionFactory;
import com.novaplay.module.operation.domain.repository.AppVersionRepository;
import com.novaplay.module.operation.domain.service.AppVersionDomainService;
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
public class AppVersionApplicationService {
    private final AppVersionRepository appVersionRepository;
    private final AppVersionDomainService appVersionDomainService;
    private final OperationCacheGateway cacheGateway;
    private final OutboxApplicationService outboxService;
    private final DomainEventPublisher eventPublisher;
    private final Clock clock;

    @Transactional(rollbackFor = Exception.class)
    public Long create(CreateAppVersionCommand command) {
        if (appVersionRepository.existsByPlatformAndCode(command.getPlatform(), command.getVersionCode())) {
            throw new BusinessException(OperationErrorCode.DUPLICATE_APP_VERSION);
        }
        AppVersion version = AppVersionFactory.create(command.getPlatform(), command.getVersionName(),
                command.getVersionCode(), command.getReleaseChannel(),
                Boolean.TRUE.equals(command.getForceUpdate()), command.getMinSupportVersionCode(),
                command.getDownloadUrl(), command.getGrayRatio() == null ? 0 : command.getGrayRatio(),
                command.getReleaseNotes());
        version = appVersionRepository.save(version);
        enqueueChanged(version);
        cacheGateway.evictVersion(version.getPlatform());
        return version.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void grayRelease(GrayReleaseVersionCommand command) {
        AppVersion version = appVersionDomainService.require(command.getVersionId());
        version.grayRelease(command.getGrayRatio() == null ? 0 : command.getGrayRatio(), LocalDateTime.now(clock));
        appVersionRepository.update(version);
        eventPublisher.publish(new AppVersionChangedEvent(version.getPlatform(), version.getId()));
        enqueueChanged(version);
        cacheGateway.evictVersion(version.getPlatform());
    }

    @Transactional(rollbackFor = Exception.class)
    public void fullRelease(FullReleaseVersionCommand command) {
        AppVersion version = appVersionDomainService.require(command.getVersionId());
        version.fullRelease(LocalDateTime.now(clock));
        appVersionRepository.update(version);
        eventPublisher.publish(new AppVersionChangedEvent(version.getPlatform(), version.getId()));
        enqueueChanged(version);
        cacheGateway.evictVersion(version.getPlatform());
    }

    private void enqueueChanged(AppVersion version) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("platform", version.getPlatform());
        payload.put("versionName", version.getVersionName());
        payload.put("channel", version.getReleaseChannel());
        outboxService.enqueue("VersionChanged", OperationEventTopics.VERSION_CHANGED, payload);
    }
}
