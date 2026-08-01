package com.novaplay.module.marketing.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.module.marketing.api.dto.CheckInRequest;
import com.novaplay.module.marketing.api.dto.CheckInResponse;
import com.novaplay.module.marketing.api.event.MarketingEventTopics;
import com.novaplay.module.marketing.application.assembler.MarketingAssembler;
import com.novaplay.module.marketing.domain.enums.StatisticsDimension;
import com.novaplay.module.marketing.domain.event.CheckInCompletedDomainEvent;
import com.novaplay.module.marketing.domain.factory.CheckInFactory;
import com.novaplay.module.marketing.domain.gateway.MarketingCacheGateway;
import com.novaplay.module.marketing.domain.model.CheckInRecord;
import com.novaplay.module.marketing.domain.repository.CheckInRecordRepository;
import com.novaplay.module.marketing.domain.service.CheckInDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class CheckInApplicationService {
    private static final String AGGREGATE_CHECKIN = "CheckInRecord";

    private final CheckInRecordRepository checkInRecordRepository;
    private final CheckInDomainService checkInDomainService;
    private final MarketingCacheGateway cacheGateway;
    private final OutboxApplicationService outboxService;
    private final DomainEventPublisher eventPublisher;
    private final StatisticsProjectionService statisticsProjectionService;

    @Transactional(rollbackFor = Exception.class)
    public CheckInResponse recordCheckIn(CheckInRequest request) {
        ZoneId zone = request.getTimezone() == null || request.getTimezone().isBlank()
                ? ZoneId.systemDefault() : ZoneId.of(request.getTimezone());
        LocalDate today = LocalDate.now(zone);
        checkInDomainService.assertNotCheckedInToday(request.getUserId(), today);

        CheckInRecord previous = checkInRecordRepository.findLatestByUserId(request.getUserId()).orElse(null);
        LocalDate previousDate = previous == null ? null : previous.getCheckinDate();
        int previousStreak = previous == null ? 0 : previous.getContinuousDays();
        int continuousDays = CheckInFactory.resolveContinuousDays(today, previousDate, previousStreak);

        CheckInRecord record = CheckInFactory.checkIn(request.getUserId(), today, continuousDays);
        record = checkInRecordRepository.save(record);

        eventPublisher.publish(new CheckInCompletedDomainEvent(record.getUserId(),
                record.getContinuousDays(), record.getId()));
        Map<String, Object> payload = new HashMap<>();
        payload.put("userId", record.getUserId());
        payload.put("continuousDays", record.getContinuousDays());
        payload.put("timestamp", LocalDateTime.now());
        outboxService.enqueue("CheckInCompleted", MarketingEventTopics.CHECKIN_COMPLETED,
                AGGREGATE_CHECKIN, String.valueOf(record.getId()), payload);
        statisticsProjectionService.increment(StatisticsDimension.CHECKIN, "ALL", "completed", 1);

        cacheGateway.putCheckInMark(request.getUserId(), today, true);
        cacheGateway.putCheckInStreak(request.getUserId(), continuousDays);
        cacheGateway.evictCheckIn(request.getUserId(), today);
        cacheGateway.evictCheckInStreak(request.getUserId());

        return MarketingAssembler.toCheckInResponse(record, false);
    }
}
