package com.novaplay.module.marketing.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.module.marketing.api.dto.CreditPointsRequest;
import com.novaplay.module.marketing.api.dto.DeductPointsRequest;
import com.novaplay.module.marketing.api.event.MarketingEventTopics;
import com.novaplay.module.marketing.domain.enums.PointChangeType;
import com.novaplay.module.marketing.domain.event.PointChangedDomainEvent;
import com.novaplay.module.marketing.domain.factory.PointFactory;
import com.novaplay.module.marketing.domain.gateway.MarketingCacheGateway;
import com.novaplay.module.marketing.domain.model.PointAccount;
import com.novaplay.module.marketing.domain.model.PointRecord;
import com.novaplay.module.marketing.domain.repository.PointAccountRepository;
import com.novaplay.module.marketing.domain.repository.PointRecordRepository;
import com.novaplay.module.marketing.domain.service.PointDomainService;
import com.novaplay.module.marketing.domain.specification.PointSpecification;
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
public class PointApplicationService {
    private static final String AGGREGATE_POINT = "PointAccount";

    private final PointAccountRepository pointAccountRepository;
    private final PointRecordRepository pointRecordRepository;
    private final PointDomainService pointDomainService;
    private final MarketingCacheGateway cacheGateway;
    private final OutboxApplicationService outboxService;
    private final DomainEventPublisher eventPublisher;

    @Transactional(rollbackFor = Exception.class)
    public void credit(CreditPointsRequest request) {
        pointDomainService.assertIdempotentKeyAvailable(request.getIdempotentKey());
        PointAccount account = pointDomainService.findAccount(request.getUserId())
                .orElseGet(() -> pointAccountRepository.save(PointFactory.createAccount(request.getUserId())));
        long points = request.getPoints() == null ? 0L : request.getPoints();
        account.credit(points);
        pointAccountRepository.update(account);
        PointRecord record = PointFactory.createRecord(account.getId(), account.getUserId(),
                PointChangeType.EARN.name(), points, account.getAvailablePoints(),
                request.getBizType(), request.getBizId(), request.getIdempotentKey());
        pointRecordRepository.save(record);
        publishPointChanged(account, points, LocalDateTime.now());
        cacheGateway.evictPointAccount(request.getUserId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void deduct(DeductPointsRequest request) {
        pointDomainService.assertIdempotentKeyAvailable(request.getIdempotentKey());
        PointAccount account = pointDomainService.requireAccount(request.getUserId());
        long points = request.getPoints() == null ? 0L : request.getPoints();
        PointSpecification.assertSufficient(account, points);
        account.debit(points);
        pointAccountRepository.update(account);
        PointRecord record = PointFactory.createRecord(account.getId(), account.getUserId(),
                PointChangeType.SPEND.name(), points, account.getAvailablePoints(),
                request.getBizType(), request.getBizId(), request.getIdempotentKey());
        pointRecordRepository.save(record);
        publishPointChanged(account, -points, LocalDateTime.now());
        cacheGateway.evictPointAccount(request.getUserId());
    }

    private void publishPointChanged(PointAccount account, long delta, LocalDateTime now) {
        eventPublisher.publish(new PointChangedDomainEvent(account.getUserId(), delta, account.getAvailablePoints()));
        Map<String, Object> payload = new HashMap<>();
        payload.put("userId", account.getUserId());
        payload.put("delta", delta);
        payload.put("balance", account.getAvailablePoints());
        payload.put("timestamp", now);
        outboxService.enqueue("PointChanged", MarketingEventTopics.POINT_CHANGED,
                AGGREGATE_POINT, String.valueOf(account.getUserId()), payload);
    }
}
