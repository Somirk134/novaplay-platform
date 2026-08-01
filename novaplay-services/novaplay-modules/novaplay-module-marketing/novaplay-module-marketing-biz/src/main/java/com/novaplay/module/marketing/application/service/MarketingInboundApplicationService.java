package com.novaplay.module.marketing.application.service;

import com.novaplay.module.marketing.api.dto.*;
import com.novaplay.module.marketing.domain.enums.CouponIssueStatus;
import com.novaplay.module.marketing.domain.enums.TaskStatus;
import com.novaplay.module.marketing.domain.gateway.MarketingCacheGateway;
import com.novaplay.module.marketing.domain.model.CouponIssue;
import com.novaplay.module.marketing.domain.model.Task;
import com.novaplay.module.marketing.domain.repository.CouponIssueRepository;
import com.novaplay.module.marketing.domain.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class MarketingInboundApplicationService {
    private static final String TASK_TYPE_ORDER = "ORDER";
    private static final String TASK_TYPE_WALLET = "WALLET";
    private static final String TASK_TYPE_NEWBIE = "NEWBIE";

    private final MarketingCacheGateway cacheGateway;
    private final TaskApplicationService taskApplicationService;
    private final GrowthApplicationService growthApplicationService;
    private final RewardApplicationService rewardApplicationService;
    private final MembershipApplicationService membershipApplicationService;
    private final PointApplicationService pointApplicationService;
    private final InviteApplicationService inviteApplicationService;
    private final CouponApplicationService couponApplicationService;
    private final TaskRepository taskRepository;
    private final CouponIssueRepository couponIssueRepository;

    @Transactional(rollbackFor = Exception.class)
    public void handleInbound(String eventType, String eventId, Map<String, Object> payload) {
        if (!cacheGateway.tryMarkMqProcessed(eventId)) {
            log.debug("Skip duplicate inbound event {}", eventId);
            return;
        }
        if (eventType == null) {
            return;
        }
        switch (eventType) {
            case "order.completed" -> handleOrderCompleted(payload, eventId);
            case "payment.success" -> handlePaymentSuccess(payload, eventId);
            case "user.registered" -> handleUserRegistered(payload, eventId);
            case "wallet.balance.changed" -> handleWalletBalanceChanged(payload, eventId);
            case "operation.campaign.changed" -> handleCampaignChanged(payload);
            default -> log.debug("Unhandled marketing inbound event type: {}", eventType);
        }
    }

    private void handleOrderCompleted(Map<String, Object> payload, String eventId) {
        Long userId = asLong(payload, "userId");
        Long orderId = asLong(payload, "orderId");
        if (userId == null) {
            return;
        }
        progressOnlineTasks(userId, TASK_TYPE_ORDER);
        AdjustGrowthRequest growth = new AdjustGrowthRequest();
        growth.setUserId(userId);
        growth.setDelta(asInt(payload, "growthDelta", 10));
        growth.setEventType("ORDER_COMPLETED");
        growth.setBizId(orderId == null ? eventId : String.valueOf(orderId));
        growth.setIdempotentKey("order-growth:" + (orderId == null ? eventId : orderId));
        growthApplicationService.adjustGrowth(growth);

        GrantRewardRequest reward = new GrantRewardRequest();
        reward.setUserId(userId);
        reward.setRewardType("POINT");
        reward.setRewardSource("ORDER_COMPLETED");
        reward.setSourceId(orderId == null ? eventId : String.valueOf(orderId));
        reward.setIdempotentKey("order-reward:" + (orderId == null ? eventId : orderId));
        Map<String, Object> rewardPayload = new HashMap<>();
        rewardPayload.put("points", asLong(payload, "rewardPoints", 50L));
        reward.setRewardPayload(rewardPayload);
        rewardApplicationService.grant(reward);
    }

    private void handlePaymentSuccess(Map<String, Object> payload, String eventId) {
        Long userId = asLong(payload, "userId");
        Long paymentId = asLong(payload, "paymentId");
        if (userId == null) {
            return;
        }
        String levelCode = asString(payload, "levelCode");
        if (levelCode != null && !levelCode.isBlank()) {
            GrantMembershipRequest membership = new GrantMembershipRequest();
            membership.setUserId(userId);
            membership.setLevelCode(levelCode);
            membership.setSourceOrderNo(paymentId == null ? eventId : String.valueOf(paymentId));
            membershipApplicationService.grant(membership);
        }
        Long points = asLong(payload, "points", null);
        if (points != null && points > 0) {
            CreditPointsRequest credit = new CreditPointsRequest();
            credit.setUserId(userId);
            credit.setPoints(points);
            credit.setBizType("PAYMENT");
            credit.setBizId(paymentId == null ? eventId : String.valueOf(paymentId));
            credit.setIdempotentKey("payment-points:" + (paymentId == null ? eventId : paymentId));
            pointApplicationService.credit(credit);
        }
    }

    private void handleUserRegistered(Map<String, Object> payload, String eventId) {
        Long userId = asLong(payload, "userId");
        if (userId == null) {
            return;
        }
        GrantRewardRequest reward = new GrantRewardRequest();
        reward.setUserId(userId);
        reward.setRewardType("POINT");
        reward.setRewardSource("NEWBIE");
        reward.setSourceId(String.valueOf(userId));
        reward.setIdempotentKey("newbie-gift:" + userId);
        Map<String, Object> rewardPayload = new HashMap<>();
        rewardPayload.put("points", asLong(payload, "giftPoints", 100L));
        reward.setRewardPayload(rewardPayload);
        rewardApplicationService.grant(reward);

        taskApplicationService.initUserTasks(userId, TASK_TYPE_NEWBIE);

        String inviteCode = asString(payload, "inviteCode");
        if (inviteCode != null && !inviteCode.isBlank()) {
            AcceptInviteRequest accept = new AcceptInviteRequest();
            accept.setInviteCode(inviteCode);
            accept.setInviteeId(userId);
            inviteApplicationService.accept(accept);
        }
    }

    private void handleWalletBalanceChanged(Map<String, Object> payload, String eventId) {
        Long userId = asLong(payload, "userId");
        if (userId == null) {
            return;
        }
        progressOnlineTasks(userId, TASK_TYPE_WALLET);
        Long balance = asLong(payload, "balance", null);
        if (balance != null && balance > 0) {
            AdjustGrowthRequest growth = new AdjustGrowthRequest();
            growth.setUserId(userId);
            growth.setDelta(asInt(payload, "growthDelta", Math.min(100, balance.intValue() / 100)));
            growth.setEventType("WALLET_RECHARGE");
            growth.setBizId(eventId);
            growth.setIdempotentKey("wallet-growth:" + eventId);
            growthApplicationService.adjustGrowth(growth);
        }
    }

    private void handleCampaignChanged(Map<String, Object> payload) {
        Long campaignId = asLong(payload, "campaignId");
        String status = asString(payload, "status");
        if (campaignId == null || !"ONLINE".equalsIgnoreCase(status)) {
            return;
        }
        List<CouponIssue> existing = couponIssueRepository.findByCampaignId(campaignId);
        if (!existing.isEmpty()) {
            for (CouponIssue issue : existing) {
                if (issue.getStatus() != CouponIssueStatus.ONLINE) {
                    couponApplicationService.onlineIssue(issue.getId());
                }
            }
            return;
        }
        Long templateId = asLong(payload, "templateId");
        if (templateId == null) {
            log.warn("Campaign {} online without coupon templateId, skip issue creation", campaignId);
            return;
        }
        String campaignCode = asString(payload, "campaignCode");
        CreateCouponIssueRequest request = new CreateCouponIssueRequest();
        request.setIssueCode(campaignCode == null ? "CAMP-" + campaignId : "CAMP-" + campaignCode);
        request.setTemplateId(templateId);
        request.setCampaignId(campaignId);
        request.setTotalCount(asInt(payload, "totalCount", 1000));
        request.setPerUserLimit(asInt(payload, "perUserLimit", 1));
        LocalDateTime now = LocalDateTime.now();
        request.setIssueStartAt(now);
        request.setIssueEndAt(now.plusYears(1));
        request.setChannel("CAMPAIGN");
        couponApplicationService.createIssue(request);
    }

    private void progressOnlineTasks(Long userId, String taskType) {
        List<Task> tasks = taskRepository.findByTypeAndStatus(taskType, TaskStatus.ONLINE.name(), 0, 50);
        for (Task task : tasks) {
            ProgressTaskRequest progress = new ProgressTaskRequest();
            progress.setUserId(userId);
            progress.setTaskId(task.getId());
            progress.setIncrement(1);
            taskApplicationService.progress(progress);
        }
    }

    private Long asLong(Map<String, Object> payload, String key) {
        return asLong(payload, key, null);
    }

    private Long asLong(Map<String, Object> payload, String key, Long defaultValue) {
        if (payload == null || payload.get(key) == null) {
            return defaultValue;
        }
        Object value = payload.get(key);
        if (value instanceof Number number) {
            return number.longValue();
        }
        return Long.parseLong(value.toString());
    }

    private int asInt(Map<String, Object> payload, String key, int defaultValue) {
        if (payload == null || payload.get(key) == null) {
            return defaultValue;
        }
        Object value = payload.get(key);
        if (value instanceof Number number) {
            return number.intValue();
        }
        return Integer.parseInt(value.toString());
    }

    private String asString(Map<String, Object> payload, String key) {
        if (payload == null || payload.get(key) == null) {
            return null;
        }
        return payload.get(key).toString();
    }
}
