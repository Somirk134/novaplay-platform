package com.novaplay.module.marketing.infrastructure.mq;

import cn.hutool.json.JSONUtil;
import com.novaplay.module.marketing.api.event.MarketingEventTopics;
import com.novaplay.module.marketing.domain.enums.OutboxStatus;
import com.novaplay.module.marketing.domain.event.*;
import com.novaplay.module.marketing.domain.gateway.MarketingMqGateway;
import com.novaplay.module.marketing.domain.model.MarketingOutboxEvent;
import com.novaplay.module.marketing.domain.repository.OutboxRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
@Profile("!standalone")
@RequiredArgsConstructor
public class MarketingMqGatewayImpl implements MarketingMqGateway {
    private final OutboxRepository outboxRepository;

    @Override public void publishCouponClaimed(CouponClaimedDomainEvent event) {
        enqueue(event, MarketingEventTopics.COUPON_CLAIMED, payload(event.getEventId(), Map.of(
                "userCouponId", event.getUserCouponId(), "userId", event.getUserId(), "issueId", event.getIssueId())));
    }

    @Override public void publishCouponRedeemed(CouponRedeemedDomainEvent event) {
        enqueue(event, MarketingEventTopics.COUPON_REDEEMED, payload(event.getEventId(), Map.of(
                "userCouponId", event.getUserCouponId(), "userId", event.getUserId(),
                "orderId", event.getOrderId(), "discountAmount", event.getDiscountAmount())));
    }

    @Override public void publishMembershipChanged(MembershipChangedDomainEvent event) {
        enqueue(event, MarketingEventTopics.MEMBERSHIP_CHANGED, payload(event.getEventId(), Map.of(
                "membershipId", event.getMembershipId(), "userId", event.getUserId(),
                "levelCode", event.getLevelCode(), "status", event.getStatus().name())));
    }

    @Override public void publishTaskCompleted(TaskCompletedDomainEvent event) {
        enqueue(event, MarketingEventTopics.TASK_COMPLETED, payload(event.getEventId(), Map.of(
                "userId", event.getUserId(), "taskId", event.getTaskId(), "taskRecordId", event.getTaskRecordId())));
    }

    @Override public void publishCheckInCompleted(CheckInCompletedDomainEvent event) {
        enqueue(event, MarketingEventTopics.CHECKIN_COMPLETED, payload(event.getEventId(), Map.of(
                "userId", event.getUserId(), "continuousDays", event.getContinuousDays(),
                "checkInRecordId", event.getCheckInRecordId())));
    }

    @Override public void publishInviteSucceeded(InviteSucceededDomainEvent event) {
        enqueue(event, MarketingEventTopics.INVITE_SUCCEEDED, payload(event.getEventId(), Map.of(
                "inviteRecordId", event.getInviteRecordId(), "inviterId", event.getInviterId(),
                "inviteeId", event.getInviteeId())));
    }

    @Override public void publishPointChanged(PointChangedDomainEvent event) {
        enqueue(event, MarketingEventTopics.POINT_CHANGED, payload(event.getEventId(), Map.of(
                "userId", event.getUserId(), "delta", event.getDelta(), "balance", event.getBalance())));
    }

    private void enqueue(com.novaplay.common.event.DomainEvent event, String routingKey, Map<String, Object> body) {
        MarketingOutboxEvent outbox = MarketingOutboxEvent.builder()
                .eventId(event.getEventId())
                .aggregateType(event.getAggregateType())
                .aggregateId(event.getAggregateId())
                .eventType(event.getEventType())
                .routingKey(routingKey)
                .payload(JSONUtil.toJsonStr(body))
                .status(OutboxStatus.PENDING)
                .retryCount(0)
                .nextRetryAt(LocalDateTime.now())
                .build();
        outboxRepository.save(outbox);
    }

    private Map<String, Object> payload(String eventId, Map<String, Object> fields) {
        Map<String, Object> body = new LinkedHashMap<>(fields);
        body.put("eventId", eventId);
        body.put("timestamp", LocalDateTime.now());
        return body;
    }
}
