package com.novaplay.module.marketing.application.service;

import com.novaplay.module.marketing.api.event.MarketingEventTopics;
import com.novaplay.module.marketing.domain.enums.CouponIssueStatus;
import com.novaplay.module.marketing.domain.enums.StatisticsDimension;
import com.novaplay.module.marketing.domain.enums.TaskStatus;
import com.novaplay.module.marketing.domain.gateway.MarketingCacheGateway;
import com.novaplay.module.marketing.domain.model.CouponIssue;
import com.novaplay.module.marketing.domain.model.MarketingStatistics;
import com.novaplay.module.marketing.domain.model.Task;
import com.novaplay.module.marketing.domain.repository.CouponIssueRepository;
import com.novaplay.module.marketing.domain.repository.MarketingStatisticsRepository;
import com.novaplay.module.marketing.domain.repository.OutboxRepository;
import com.novaplay.module.marketing.domain.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MarketingInboundApplicationServiceTest {
    @Mock MarketingCacheGateway cacheGateway;
    @Mock TaskApplicationService taskApplicationService;
    @Mock GrowthApplicationService growthApplicationService;
    @Mock RewardApplicationService rewardApplicationService;
    @Mock MembershipApplicationService membershipApplicationService;
    @Mock PointApplicationService pointApplicationService;
    @Mock InviteApplicationService inviteApplicationService;
    @Mock CouponApplicationService couponApplicationService;
    @Mock TaskRepository taskRepository;
    @Mock CouponIssueRepository couponIssueRepository;

    MarketingInboundApplicationService inboundService;

    @BeforeEach
    void setUp() {
        inboundService = new MarketingInboundApplicationService(cacheGateway, taskApplicationService,
                growthApplicationService, rewardApplicationService, membershipApplicationService,
                pointApplicationService, inviteApplicationService, couponApplicationService,
                taskRepository, couponIssueRepository);
    }

    @Test
    void skipDuplicateEvent() {
        when(cacheGateway.tryMarkMqProcessed("dup")).thenReturn(false);
        inboundService.handleInbound("order.completed", "dup", Map.of("userId", 1L));
        verifyNoInteractions(taskApplicationService);
    }

    @Test
    void handleOrderCompleted() {
        when(cacheGateway.tryMarkMqProcessed("e1")).thenReturn(true);
        Task task = Task.builder().id(5L).taskCode("O1").status(TaskStatus.ONLINE).build();
        when(taskRepository.findByTypeAndStatus("ORDER", TaskStatus.ONLINE.name(), 0, 50)).thenReturn(List.of(task));
        inboundService.handleInbound("order.completed", "e1", Map.of("userId", 1L, "orderId", 100L));
        verify(taskApplicationService).progress(any());
        verify(growthApplicationService).adjustGrowth(any());
        verify(rewardApplicationService).grant(any());
    }

    @Test
    void handlePaymentSuccess() {
        when(cacheGateway.tryMarkMqProcessed("e2")).thenReturn(true);
        inboundService.handleInbound("payment.success", "e2", Map.of(
                "userId", 1L, "paymentId", 200L, "levelCode", "GOLD", "points", 50L));
        verify(membershipApplicationService).grant(any());
        verify(pointApplicationService).credit(any());
    }

    @Test
    void handleUserRegistered() {
        when(cacheGateway.tryMarkMqProcessed("e3")).thenReturn(true);
        inboundService.handleInbound("user.registered", "e3", Map.of(
                "userId", 1L, "inviteCode", "INV001"));
        verify(rewardApplicationService).grant(any());
        verify(taskApplicationService).initUserTasks(1L, "NEWBIE");
        verify(inviteApplicationService).accept(any());
    }

    @Test
    void handleWalletBalanceChanged() {
        when(cacheGateway.tryMarkMqProcessed("e4")).thenReturn(true);
        Task task = Task.builder().id(6L).taskCode("W1").status(TaskStatus.ONLINE).build();
        when(taskRepository.findByTypeAndStatus("WALLET", TaskStatus.ONLINE.name(), 0, 50)).thenReturn(List.of(task));
        inboundService.handleInbound("wallet.balance.changed", "e4", Map.of("userId", 1L, "balance", 500L));
        verify(taskApplicationService).progress(any());
        verify(growthApplicationService).adjustGrowth(any());
    }

    @Test
    void handleCampaignChangedOnlineExistingIssue() {
        when(cacheGateway.tryMarkMqProcessed("e5")).thenReturn(true);
        CouponIssue issue = CouponIssue.builder().id(10L).campaignId(99L).status(CouponIssueStatus.DRAFT).build();
        when(couponIssueRepository.findByCampaignId(99L)).thenReturn(List.of(issue));
        inboundService.handleInbound("operation.campaign.changed", "e5", Map.of("campaignId", 99L, "status", "ONLINE"));
        verify(couponApplicationService).onlineIssue(10L);
        verify(couponApplicationService, never()).createIssue(any());
    }

    @Test
    void handleCampaignChangedCreateIssue() {
        when(cacheGateway.tryMarkMqProcessed("e6")).thenReturn(true);
        when(couponIssueRepository.findByCampaignId(100L)).thenReturn(List.of());
        when(couponApplicationService.createIssue(any())).thenReturn(20L);
        inboundService.handleInbound("operation.campaign.changed", "e6", Map.of(
                "campaignId", 100L, "status", "ONLINE", "templateId", 1L, "campaignCode", "C1"));
        verify(couponApplicationService).createIssue(any());
    }

    @Test
    void ignoreUnknownEventType() {
        when(cacheGateway.tryMarkMqProcessed("e7")).thenReturn(true);
        inboundService.handleInbound("unknown.event", "e7", Map.of());
        verifyNoInteractions(taskApplicationService, growthApplicationService, rewardApplicationService);
    }

    @Test
    void skipWhenUserIdMissing() {
        when(cacheGateway.tryMarkMqProcessed("e8")).thenReturn(true);
        inboundService.handleInbound("order.completed", "e8", Map.of("orderId", 1L));
        inboundService.handleInbound("payment.success", "e8b", Map.of("paymentId", 1L));
        inboundService.handleInbound("user.registered", "e8c", Map.of());
        inboundService.handleInbound("wallet.balance.changed", "e8d", Map.of("balance", 1L));
        verifyNoInteractions(taskApplicationService, growthApplicationService, rewardApplicationService,
                membershipApplicationService, pointApplicationService, inviteApplicationService);
    }

    @Test
    void skipCampaignWhenNotOnline() {
        when(cacheGateway.tryMarkMqProcessed("e9")).thenReturn(true);
        inboundService.handleInbound("operation.campaign.changed", "e9", Map.of("campaignId", 1L, "status", "OFFLINE"));
        verifyNoInteractions(couponApplicationService);
    }
}
