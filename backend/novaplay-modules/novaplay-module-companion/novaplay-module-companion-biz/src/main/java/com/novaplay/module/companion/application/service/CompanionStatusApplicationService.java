package com.novaplay.module.companion.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.application.command.UpdateAcceptCommand;
import com.novaplay.module.companion.application.command.UpdateOnlineCommand;
import com.novaplay.module.companion.domain.enums.AcceptMode;
import com.novaplay.module.companion.domain.enums.AcceptStatusType;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import com.novaplay.module.companion.domain.enums.OnlineStatusType;
import com.novaplay.module.companion.domain.event.CompanionAcceptChangedEvent;
import com.novaplay.module.companion.domain.event.CompanionOnlineChangedEvent;
import com.novaplay.module.companion.domain.gateway.CompanionCacheGateway;
import com.novaplay.module.companion.domain.model.AcceptStatus;
import com.novaplay.module.companion.domain.model.OnlineStatus;
import com.novaplay.module.companion.domain.repository.AcceptStatusRepository;
import com.novaplay.module.companion.domain.repository.CompanionRepository;
import com.novaplay.module.companion.domain.repository.OnlineStatusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CompanionStatusApplicationService {

    private final CompanionRepository companionRepository;
    private final OnlineStatusRepository onlineStatusRepository;
    private final AcceptStatusRepository acceptStatusRepository;
    private final CompanionCacheGateway cacheGateway;
    private final DomainEventPublisher eventPublisher;
    private final Clock clock;

    @Transactional(rollbackFor = Exception.class)
    public void updateOnline(UpdateOnlineCommand cmd) {
        companionRepository.findById(cmd.getCompanionId())
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.COMPANION_NOT_FOUND));
        OnlineStatus status = onlineStatusRepository.findByCompanionId(cmd.getCompanionId())
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.ONLINE_STATUS_NOT_FOUND));
        LocalDateTime now = LocalDateTime.now(clock);
        OnlineStatusType type = OnlineStatusType.valueOf(cmd.getStatus());
        switch (type) {
            case ONLINE -> status.goOnline(now, cmd.getDeviceType(), cmd.getClientIp());
            case BUSY -> status.goBusy(cmd.getBusyReason(), now);
            case OFFLINE -> status.goOffline(now);
            default -> throw new BusinessException(CompanionErrorCode.INVALID_COMPANION_STATUS);
        }
        onlineStatusRepository.update(status);
        eventPublisher.publish(new CompanionOnlineChangedEvent(cmd.getCompanionId(), type.name()));
        cacheGateway.evictOnline(cmd.getCompanionId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateAccept(UpdateAcceptCommand cmd) {
        companionRepository.findById(cmd.getCompanionId())
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.COMPANION_NOT_FOUND));
        AcceptStatus status = acceptStatusRepository.findByCompanionId(cmd.getCompanionId())
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.ACCEPT_STATUS_NOT_FOUND));
        if (cmd.getAcceptMode() != null) {
            status.setMode(AcceptMode.valueOf(cmd.getAcceptMode()));
        }
        if (cmd.getAcceptStatus() != null) {
            AcceptStatusType acceptType = AcceptStatusType.valueOf(cmd.getAcceptStatus());
            switch (acceptType) {
                case OPEN -> status.open();
                case PAUSED -> status.pause();
                case CLOSED -> status.close();
            }
        }
        if (cmd.getMaxConcurrentOrders() != null) {
            status = AcceptStatus.builder()
                    .id(status.getId())
                    .companionId(status.getCompanionId())
                    .acceptMode(status.getAcceptMode())
                    .acceptStatus(status.getAcceptStatus())
                    .maxConcurrentOrders(cmd.getMaxConcurrentOrders())
                    .autoAcceptGameIds(cmd.getAutoAcceptGameIds() != null
                            ? cmd.getAutoAcceptGameIds() : status.getAutoAcceptGameIds())
                    .autoAcceptTimeRange(cmd.getAutoAcceptTimeRange() != null
                            ? cmd.getAutoAcceptTimeRange() : status.getAutoAcceptTimeRange())
                    .restUntil(status.getRestUntil())
                    .lastAcceptAt(status.getLastAcceptAt())
                    .todayAcceptCount(status.getTodayAcceptCount())
                    .build();
        }
        acceptStatusRepository.update(status);
        eventPublisher.publish(new CompanionAcceptChangedEvent(
                cmd.getCompanionId(), status.getAcceptMode().name()));
        cacheGateway.evictAccept(cmd.getCompanionId());
    }
}
