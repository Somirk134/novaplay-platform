package com.novaplay.module.marketing.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.module.marketing.api.dto.AcceptInviteRequest;
import com.novaplay.module.marketing.api.dto.RecordInviteRequest;
import com.novaplay.module.marketing.api.event.MarketingEventTopics;
import com.novaplay.module.marketing.domain.event.InviteSucceededDomainEvent;
import com.novaplay.module.marketing.domain.enums.StatisticsDimension;
import com.novaplay.module.marketing.domain.factory.InviteFactory;
import com.novaplay.module.marketing.domain.gateway.MarketingCacheGateway;
import com.novaplay.module.marketing.domain.model.InviteRecord;
import com.novaplay.module.marketing.domain.repository.InviteRecordRepository;
import com.novaplay.module.marketing.domain.service.InviteDomainService;
import com.novaplay.module.marketing.domain.specification.InviteSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class InviteApplicationService {
    private static final long DAILY_INVITE_LIMIT = 20L;
    private static final long TOTAL_INVITE_LIMIT = 200L;
    private static final String AGGREGATE_INVITE = "InviteRecord";
    private static final String QUOTA_DAILY = "daily";
    private static final String QUOTA_TOTAL = "total";

    private final InviteRecordRepository inviteRecordRepository;
    private final InviteDomainService inviteDomainService;
    private final MarketingCacheGateway cacheGateway;
    private final OutboxApplicationService outboxService;
    private final DomainEventPublisher eventPublisher;
    private final StatisticsProjectionService statisticsProjectionService;

    @Transactional(rollbackFor = Exception.class)
    public Long record(RecordInviteRequest request) {
        LocalDateTime now = LocalDateTime.now();
        long dailyCount = cacheGateway.getInviteQuotaCount(request.getInviterId(), QUOTA_DAILY)
                .orElseGet(() -> inviteRecordRepository.countByInviterSince(
                        request.getInviterId(), now.toLocalDate().atStartOfDay()));
        long totalCount = cacheGateway.getInviteQuotaCount(request.getInviterId(), QUOTA_TOTAL)
                .orElse(dailyCount);
        InviteSpecification.assertQuotaNotExceeded(dailyCount, DAILY_INVITE_LIMIT, TOTAL_INVITE_LIMIT);

        InviteRecord record = InviteFactory.create(request.getInviterId(), request.getChannel(), now);
        record = inviteRecordRepository.save(record);

        cacheGateway.putInviteQuotaCount(request.getInviterId(), QUOTA_DAILY, dailyCount + 1);
        cacheGateway.putInviteQuotaCount(request.getInviterId(), QUOTA_TOTAL, totalCount + 1);
        cacheGateway.evictInviteQuota(request.getInviterId());
        return record.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void accept(AcceptInviteRequest request) {
        LocalDateTime now = LocalDateTime.now();
        InviteRecord record = inviteDomainService.requireByCode(request.getInviteCode());
        inviteDomainService.findByInviteeId(request.getInviteeId()).ifPresent(existing -> {
            throw new com.novaplay.common.exception.BusinessException(
                    com.novaplay.module.marketing.domain.enums.MarketingErrorCode.COUPON_STATUS_INVALID);
        });
        record.accept(request.getInviteeId(), now);
        inviteRecordRepository.update(record);

        eventPublisher.publish(new InviteSucceededDomainEvent(record.getId(),
                record.getInviterId(), record.getInviteeId()));
        Map<String, Object> payload = new HashMap<>();
        payload.put("inviterId", record.getInviterId());
        payload.put("inviteeId", record.getInviteeId());
        payload.put("timestamp", now);
        outboxService.enqueue("InviteSucceeded", MarketingEventTopics.INVITE_SUCCEEDED,
                AGGREGATE_INVITE, String.valueOf(record.getId()), payload);
        statisticsProjectionService.increment(StatisticsDimension.INVITE, "ALL", "succeeded", 1);
    }
}
