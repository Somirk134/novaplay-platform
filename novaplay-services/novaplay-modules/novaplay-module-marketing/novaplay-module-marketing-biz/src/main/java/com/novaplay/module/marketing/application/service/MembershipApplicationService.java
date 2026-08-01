package com.novaplay.module.marketing.application.service;

import cn.hutool.json.JSONUtil;
import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.module.marketing.api.dto.CancelMembershipRequest;
import com.novaplay.module.marketing.api.dto.CreateMembershipLevelRequest;
import com.novaplay.module.marketing.api.dto.GrantMembershipRequest;
import com.novaplay.module.marketing.api.dto.UpdateMembershipLevelRequest;
import com.novaplay.module.marketing.api.event.MarketingEventTopics;
import com.novaplay.module.marketing.domain.enums.GrowthOwnerType;
import com.novaplay.module.marketing.domain.enums.MembershipStatus;
import com.novaplay.module.marketing.domain.enums.StatisticsDimension;
import com.novaplay.module.marketing.domain.event.MembershipChangedDomainEvent;
import com.novaplay.module.marketing.domain.factory.MembershipFactory;
import com.novaplay.module.marketing.domain.gateway.MarketingCacheGateway;
import com.novaplay.module.marketing.domain.model.GrowthLevel;
import com.novaplay.module.marketing.domain.model.Membership;
import com.novaplay.module.marketing.domain.repository.GrowthLevelRepository;
import com.novaplay.module.marketing.domain.repository.MembershipRepository;
import com.novaplay.module.marketing.domain.service.MembershipDomainService;
import com.novaplay.module.marketing.domain.specification.MembershipSpecification;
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
public class MembershipApplicationService {
    private static final String AGGREGATE_MEMBERSHIP = "Membership";
    private static final String AGGREGATE_LEVEL = "MembershipLevel";

    private final MembershipRepository membershipRepository;
    private final GrowthLevelRepository growthLevelRepository;
    private final MembershipDomainService membershipDomainService;
    private final MarketingCacheGateway cacheGateway;
    private final OutboxApplicationService outboxService;
    private final DomainEventPublisher eventPublisher;
    private final StatisticsProjectionService statisticsProjectionService;

    @Transactional(rollbackFor = Exception.class)
    public Long grant(GrantMembershipRequest request) {
        return subscribe(request);
    }

    @Transactional(rollbackFor = Exception.class)
    public Long subscribe(GrantMembershipRequest request) {
        LocalDateTime now = LocalDateTime.now();
        MembershipSpecification.assertNoActiveMembership(membershipDomainService.findActive(request.getUserId()));
        GrowthLevel level = growthLevelRepository.findByCode(request.getLevelCode(), GrowthOwnerType.USER)
                .orElseGet(() -> GrowthLevel.create(request.getLevelCode(), request.getLevelCode(), 0, GrowthOwnerType.USER));
        LocalDateTime endAt = now.plusYears(1);
        Membership membership = MembershipFactory.grantActive(request.getUserId(), request.getLevelCode(),
                now, endAt, level.getPrivilegesJson(), request.getSourceOrderNo(), now);
        if (Boolean.TRUE.equals(request.getAutoRenew())) {
            membership.enableAutoRenew();
        }
        membership = membershipRepository.save(membership);
        publishMembershipChanged(membership, now);
        cacheGateway.evictMembership(request.getUserId());
        return membership.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void cancel(CancelMembershipRequest request) {
        Membership membership = request.getMembershipId() != null
                ? membershipDomainService.require(request.getMembershipId())
                : membershipDomainService.findActive(request.getUserId()).orElseThrow();
        if (!MembershipSpecification.canCancel(membership)) {
            return;
        }
        membership.cancel();
        membershipRepository.update(membership);
        publishMembershipChanged(membership, LocalDateTime.now());
        cacheGateway.evictMembership(membership.getUserId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void createLevel(CreateMembershipLevelRequest request) {
        GrowthLevel level = GrowthLevel.create(request.getLevelCode(), request.getLevelName(), 0, GrowthOwnerType.USER);
        if (request.getPrivilegesJson() != null) {
            level.update(request.getLevelName(), 0, null,
                    JSONUtil.toJsonStr(request.getPrivilegesJson()),
                    request.getSortOrder() == null ? 0 : request.getSortOrder());
        }
        growthLevelRepository.save(level);
        cacheGateway.evictMembershipLevel(level.getLevelCode());
        Map<String, Object> payload = new HashMap<>();
        payload.put("levelCode", level.getLevelCode());
        payload.put("timestamp", LocalDateTime.now());
        outboxService.enqueue("GrowthLevelChanged", MarketingEventTopics.GROWTH_LEVEL_CHANGED,
                AGGREGATE_LEVEL, level.getLevelCode(), payload);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateLevel(UpdateMembershipLevelRequest request) {
        GrowthLevel level = growthLevelRepository.findByCode(request.getLevelCode(), GrowthOwnerType.USER)
                .orElseThrow();
        level.update(request.getLevelName(), level.getMinGrowthValue(), level.getMaxGrowthValue(),
                request.getPrivilegesJson() == null ? level.getPrivilegesJson() : JSONUtil.toJsonStr(request.getPrivilegesJson()),
                level.getSortOrder());
        if (request.getStatus() != null) {
            if ("ENABLED".equals(request.getStatus())) level.enable();
            else if ("DISABLED".equals(request.getStatus())) level.disable();
        }
        growthLevelRepository.update(level);
        cacheGateway.evictMembershipLevel(level.getLevelCode());
        Map<String, Object> payload = new HashMap<>();
        payload.put("levelCode", level.getLevelCode());
        payload.put("timestamp", LocalDateTime.now());
        outboxService.enqueue("GrowthLevelChanged", MarketingEventTopics.GROWTH_LEVEL_CHANGED,
                AGGREGATE_LEVEL, level.getLevelCode(), payload);
    }

    private void publishMembershipChanged(Membership membership, LocalDateTime now) {
        eventPublisher.publish(new MembershipChangedDomainEvent(membership.getId(), membership.getUserId(),
                membership.getLevelCode(), membership.getStatus()));
        Map<String, Object> payload = new HashMap<>();
        payload.put("userId", membership.getUserId());
        payload.put("levelCode", membership.getLevelCode());
        payload.put("status", membership.getStatus().name());
        payload.put("timestamp", now);
        outboxService.enqueue("MembershipChanged", MarketingEventTopics.MEMBERSHIP_CHANGED,
                AGGREGATE_MEMBERSHIP, String.valueOf(membership.getId()), payload);
        if (membership.getStatus() == MembershipStatus.ACTIVE) {
            statisticsProjectionService.increment(StatisticsDimension.MEMBERSHIP,
                    membership.getLevelCode(), "active", 1);
            statisticsProjectionService.increment(StatisticsDimension.MEMBERSHIP,
                    membership.getLevelCode(), "new", 1);
        } else if (membership.getStatus() == MembershipStatus.CANCELLED) {
            statisticsProjectionService.increment(StatisticsDimension.MEMBERSHIP,
                    membership.getLevelCode(), "cancelled", 1);
        } else if (membership.getStatus() == MembershipStatus.EXPIRED) {
            statisticsProjectionService.increment(StatisticsDimension.MEMBERSHIP,
                    membership.getLevelCode(), "expired", 1);
        }
    }
}
