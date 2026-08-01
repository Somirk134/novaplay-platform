package com.novaplay.module.marketing.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.common.pojo.PageResult;
import com.novaplay.module.marketing.api.dto.*;
import com.novaplay.module.marketing.domain.enums.*;
import com.novaplay.module.marketing.domain.factory.CouponFactory;
import com.novaplay.module.marketing.domain.gateway.MarketingCacheGateway;
import com.novaplay.module.marketing.domain.model.*;
import com.novaplay.module.marketing.domain.repository.*;
import com.novaplay.module.marketing.domain.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplicationServicesCoverageTest {
    @Mock CouponTemplateRepository templateRepository;
    @Mock CouponIssueRepository issueRepository;
    @Mock UserCouponRepository userCouponRepository;
    @Mock MembershipRepository membershipRepository;
    @Mock GrowthLevelRepository growthLevelRepository;
    @Mock UserGrowthRepository userGrowthRepository;
    @Mock TaskRepository taskRepository;
    @Mock TaskRecordRepository taskRecordRepository;
    @Mock CheckInRecordRepository checkInRecordRepository;
    @Mock InviteRecordRepository inviteRecordRepository;
    @Mock PointAccountRepository pointAccountRepository;
    @Mock PointRecordRepository pointRecordRepository;
    @Mock RewardRecordRepository rewardRecordRepository;
    @Mock MarketingCacheGateway cacheGateway;
    @Mock DomainEventPublisher eventPublisher;
    @Mock OutboxRepository outboxRepository;
    @Mock StatisticsProjectionService statisticsProjectionService;
    @Mock TaskApplicationService taskApplicationService;
    @Mock GrowthApplicationService growthApplicationService;
    @Mock RewardApplicationService rewardApplicationService;
    @Mock MembershipApplicationService membershipApplicationService;
    @Mock PointApplicationService pointApplicationService;
    @Mock InviteApplicationService inviteApplicationService;
    @Mock CouponApplicationService couponApplicationService;
    @Mock CouponIssueRepository couponIssueRepository;

    CouponDomainService couponDomainService;
    MembershipDomainService membershipDomainService;
    TaskDomainService taskDomainService;
    CheckInDomainService checkInDomainService;
    InviteDomainService inviteDomainService;
    PointDomainService pointDomainService;
    OutboxApplicationService outboxService;
    CouponApplicationService couponService;
    MembershipApplicationService membershipService;
    TaskApplicationService taskService;
    CheckInApplicationService checkInService;
    InviteApplicationService inviteService;
    PointApplicationService pointService;
    MarketingInboundApplicationService inboundService;

    @BeforeEach void setUp() {
        couponDomainService = new CouponDomainService(templateRepository, issueRepository, userCouponRepository);
        membershipDomainService = new MembershipDomainService(membershipRepository);
        taskDomainService = new TaskDomainService(taskRepository, taskRecordRepository);
        checkInDomainService = new CheckInDomainService(checkInRecordRepository);
        inviteDomainService = new InviteDomainService(inviteRecordRepository);
        pointDomainService = new PointDomainService(pointAccountRepository, pointRecordRepository);
        outboxService = new OutboxApplicationService(outboxRepository);
        when(outboxRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        couponService = new CouponApplicationService(templateRepository, issueRepository, userCouponRepository,
                couponDomainService, cacheGateway, outboxService, eventPublisher, statisticsProjectionService);
        membershipService = new MembershipApplicationService(membershipRepository, growthLevelRepository,
                membershipDomainService, cacheGateway, outboxService, eventPublisher, statisticsProjectionService);
        taskService = new TaskApplicationService(taskRepository, taskRecordRepository, taskDomainService,
                null, cacheGateway, outboxService, eventPublisher, statisticsProjectionService);
        checkInService = new CheckInApplicationService(checkInRecordRepository, checkInDomainService,
                cacheGateway, outboxService, eventPublisher, statisticsProjectionService);
        inviteService = new InviteApplicationService(inviteRecordRepository, inviteDomainService,
                cacheGateway, outboxService, eventPublisher, statisticsProjectionService);
        pointService = new PointApplicationService(pointAccountRepository, pointRecordRepository,
                pointDomainService, cacheGateway, outboxService, eventPublisher);
        inboundService = new MarketingInboundApplicationService(cacheGateway, taskApplicationService,
                growthApplicationService, rewardApplicationService, membershipApplicationService,
                pointApplicationService, inviteApplicationService, couponApplicationService,
                taskRepository, couponIssueRepository);

        lenient().when(cacheGateway.getInviteQuotaCount(anyLong(), anyString())).thenReturn(Optional.empty());
        lenient().when(cacheGateway.tryDecrCouponStock(anyLong())).thenReturn(true);
        lenient().when(cacheGateway.executeWithCouponLock(anyLong(), any())).thenAnswer(inv -> inv.getArgument(1, java.util.function.Supplier.class).get());
    }

    @Test void couponCreateClaimLockRedeem() {
        when(templateRepository.save(any())).thenAnswer(inv -> {
            CouponTemplate t = inv.getArgument(0);
            return CouponTemplate.builder().id(1L).templateCode(t.getTemplateCode())
                    .templateName(t.getTemplateName()).couponType(t.getCouponType())
                    .discountValue(t.getDiscountValue()).thresholdAmount(t.getThresholdAmount())
                    .validType(t.getValidType()).scopeType(t.getScopeType())
                    .status(t.getStatus()).validDays(7).build();
        });
        CreateCouponTemplateRequest createReq = new CreateCouponTemplateRequest();
        createReq.setTemplateCode("T1");
        createReq.setTemplateName("name");
        createReq.setCouponType("FULL_REDUCTION");
        createReq.setDiscountValue(100L);
        createReq.setThresholdAmount(50L);
        assertEquals(1L, couponService.createTemplate(createReq));

        LocalDateTime now = LocalDateTime.now();
        CouponTemplate template = CouponTemplate.builder().id(1L).templateCode("T1")
                .couponType(CouponType.FULL_REDUCTION).discountValue(100).thresholdAmount(50)
                .validType(ValidType.FIXED_DAYS).validDays(7).scopeType(ScopeType.ALL)
                .status(CouponTemplateStatus.ENABLED).build();
        when(templateRepository.findById(1L)).thenReturn(Optional.of(template));
        UpdateCouponTemplateRequest updReq = new UpdateCouponTemplateRequest();
        updReq.setId(1L);
        updReq.setTemplateName("updated");
        couponService.updateTemplate(updReq);

        when(issueRepository.save(any())).thenAnswer(inv -> {
            CouponIssue i = inv.getArgument(0);
            return CouponIssue.builder().id(10L).issueCode(i.getIssueCode()).templateId(i.getTemplateId())
                    .totalCount(i.getTotalCount()).claimedCount(0).remainingCount(i.getTotalCount())
                    .perUserLimit(i.getPerUserLimit()).issueStartAt(i.getIssueStartAt())
                    .issueEndAt(i.getIssueEndAt()).status(CouponIssueStatus.ONLINE).build();
        });
        CreateCouponIssueRequest issueReq = new CreateCouponIssueRequest();
        issueReq.setIssueCode("I1");
        issueReq.setTemplateId(1L);
        issueReq.setTotalCount(100);
        issueReq.setPerUserLimit(2);
        issueReq.setIssueStartAt(now.minusDays(1));
        issueReq.setIssueEndAt(now.plusDays(1));
        assertEquals(10L, couponService.createIssue(issueReq));

        when(issueRepository.findById(10L)).thenReturn(Optional.of(CouponIssue.builder().id(10L).templateId(1L)
                .status(CouponIssueStatus.DRAFT).build()));
        couponService.onlineIssue(10L);
        verify(issueRepository).update(any());

        CouponIssue issue = CouponIssue.builder().id(10L).templateId(1L).totalCount(100)
                .claimedCount(0).remainingCount(100).perUserLimit(2)
                .issueStartAt(now.minusDays(1)).issueEndAt(now.plusDays(1))
                .status(CouponIssueStatus.ONLINE).build();
        when(issueRepository.findById(10L)).thenReturn(Optional.of(issue));
        when(userCouponRepository.countByUserAndIssue(1L, 10L)).thenReturn(0L);
        when(userCouponRepository.save(any())).thenAnswer(inv -> {
            UserCoupon c = inv.getArgument(0);
            return UserCoupon.builder().id(100L).userId(c.getUserId()).templateId(c.getTemplateId())
                    .issueId(c.getIssueId()).couponCode(c.getCouponCode()).status(c.getStatus())
                    .claimedAt(c.getClaimedAt()).expireAt(c.getExpireAt()).build();
        });
        ClaimCouponRequest claimReq = new ClaimCouponRequest();
        claimReq.setUserId(1L);
        claimReq.setIssueId(10L);
        assertNotNull(couponService.claim(claimReq));

        UserCoupon locked = UserCoupon.builder().id(100L).userId(1L).templateId(1L).issueId(10L)
                .couponCode("CU001").status(CouponStatus.AVAILABLE)
                .claimedAt(now).expireAt(now.plusDays(7)).build();
        when(userCouponRepository.findById(100L)).thenReturn(Optional.of(locked));
        LockCouponRequest lockReq = new LockCouponRequest();
        lockReq.setUserCouponId(100L);
        lockReq.setUserId(1L);
        lockReq.setOrderId(200L);
        couponService.lock(lockReq);

        UserCoupon lockedCoupon = UserCoupon.builder().id(100L).userId(1L).templateId(1L)
                .couponCode("CU001").status(CouponStatus.LOCKED).lockOrderId(200L)
                .claimedAt(now).expireAt(now.plusDays(7)).build();
        when(userCouponRepository.findById(100L)).thenReturn(Optional.of(lockedCoupon));
        RedeemCouponRequest redeemReq = new RedeemCouponRequest();
        redeemReq.setUserCouponId(100L);
        redeemReq.setUserId(1L);
        redeemReq.setOrderId(200L);
        redeemReq.setIdempotentKey("rk1");
        assertNotNull(couponService.redeem(redeemReq));

        PreviewCouponDiscountQuery preview = new PreviewCouponDiscountQuery();
        preview.setUserCouponId(100L);
        preview.setUserId(1L);
        preview.setOrderAmount(1000L);
        preview.setGameId(1L);
        preview.setCompanionId(2L);
        when(userCouponRepository.findById(100L)).thenReturn(Optional.of(
                UserCoupon.builder().id(100L).userId(1L).templateId(1L).status(CouponStatus.AVAILABLE)
                        .expireAt(now.plusDays(7)).build()));
        assertNotNull(couponService.previewDiscount(preview));
    }

    @Test void membershipTaskCheckInInvitePointInbound() {
        LocalDateTime now = LocalDateTime.now();
        when(membershipRepository.save(any())).thenAnswer(inv -> {
            Membership m = inv.getArgument(0);
            return Membership.builder().id(1L).userId(m.getUserId()).levelCode(m.getLevelCode())
                    .status(m.getStatus()).startAt(m.getStartAt()).endAt(m.getEndAt())
                    .autoRenew(m.isAutoRenew()).build();
        });
        when(membershipRepository.findActiveByUserId(1L)).thenReturn(Optional.empty());
        when(growthLevelRepository.findByCode("GOLD", GrowthOwnerType.USER)).thenReturn(Optional.empty());
        GrantMembershipRequest grantReq = new GrantMembershipRequest();
        grantReq.setUserId(1L);
        grantReq.setLevelCode("GOLD");
        assertEquals(1L, membershipService.subscribe(grantReq));

        Membership active = Membership.builder().id(1L).userId(1L).levelCode("GOLD")
                .status(MembershipStatus.ACTIVE).startAt(now.minusDays(1)).endAt(now.plusYears(1)).build();
        when(membershipRepository.findActiveByUserId(1L)).thenReturn(Optional.of(active));
        CancelMembershipRequest cancelReq = new CancelMembershipRequest();
        cancelReq.setUserId(1L);
        membershipService.cancel(cancelReq);

        when(taskRepository.save(any())).thenAnswer(inv -> {
            Task t = inv.getArgument(0);
            return Task.builder().id(5L).taskCode(t.getTaskCode()).taskName(t.getTaskName())
                    .taskType(t.getTaskType()).targetValue(t.getTargetValue())
                    .rewardType(t.getRewardType()).rewardValue(t.getRewardValue())
                    .status(t.getStatus()).build();
        });
        CreateTaskRequest taskReq = new CreateTaskRequest();
        taskReq.setTaskCode("TK1");
        taskReq.setTaskName("task");
        taskReq.setTaskType("DAILY");
        taskReq.setTargetValue(3);
        taskReq.setRewardType("POINT");
        taskReq.setRewardValue("10");
        assertEquals(5L, taskService.create(taskReq));

        Task newbieTask = Task.builder().id(6L).taskCode("NB1").taskType("NEWBIE")
                .status(TaskStatus.ONLINE).targetValue(1).build();
        when(taskRepository.findByTypeAndStatus("NEWBIE", TaskStatus.ONLINE.name(), 0, 50))
                .thenReturn(List.of(newbieTask));
        when(taskRecordRepository.findByUserAndTask(1L, 6L)).thenReturn(Optional.empty());
        when(taskRecordRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        taskService.initUserTasks(1L, "NEWBIE");
        verify(taskRecordRepository).save(any());

        Task task = Task.builder().id(5L).taskCode("TK1").targetValue(3)
                .status(TaskStatus.ONLINE).startAt(now.minusDays(1)).endAt(now.plusDays(1))
                .rewardType(RewardType.POINT).rewardValue("10").build();
        when(taskRepository.findById(5L)).thenReturn(Optional.of(task));
        when(taskRecordRepository.findByUserAndTask(1L, 5L)).thenReturn(Optional.empty());
        when(taskRecordRepository.save(any())).thenAnswer(inv -> {
            TaskRecord r = inv.getArgument(0);
            return TaskRecord.builder().id(20L).userId(r.getUserId()).taskId(r.getTaskId())
                    .progress(r.getProgress()).status(r.getStatus()).build();
        });
        ProgressTaskRequest progressReq = new ProgressTaskRequest();
        progressReq.setUserId(1L);
        progressReq.setTaskId(5L);
        progressReq.setIncrement(3);
        assertNotNull(taskService.progress(progressReq));

        when(checkInRecordRepository.findByUserAndDate(anyLong(), any())).thenReturn(Optional.empty());
        when(checkInRecordRepository.findLatestByUserId(1L)).thenReturn(Optional.empty());
        when(checkInRecordRepository.save(any())).thenAnswer(inv -> {
            CheckInRecord r = inv.getArgument(0);
            return CheckInRecord.builder().id(30L).userId(r.getUserId()).checkinDate(r.getCheckinDate())
                    .continuousDays(r.getContinuousDays()).rewardStatus(r.getRewardStatus()).build();
        });
        CheckInRequest checkInReq = new CheckInRequest();
        checkInReq.setUserId(1L);
        assertNotNull(checkInService.recordCheckIn(checkInReq));

        when(inviteRecordRepository.save(any())).thenAnswer(inv -> {
            InviteRecord r = inv.getArgument(0);
            return InviteRecord.builder().id(40L).inviterId(r.getInviterId()).inviteCode(r.getInviteCode())
                    .status(r.getStatus()).invitedAt(r.getInvitedAt()).build();
        });
        when(inviteRecordRepository.countByInviterSince(anyLong(), any())).thenReturn(0L);
        RecordInviteRequest inviteReq = new RecordInviteRequest();
        inviteReq.setInviterId(1L);
        inviteReq.setChannel("APP");
        assertEquals(40L, inviteService.record(inviteReq));

        InviteRecord invite = InviteRecord.builder().id(40L).inviterId(1L).inviteCode("INV001")
                .status(InviteStatus.PENDING).invitedAt(now).build();
        when(inviteRecordRepository.findByInviteCode("INV001")).thenReturn(Optional.of(invite));
        when(inviteRecordRepository.findByInviteeId(2L)).thenReturn(Optional.empty());
        AcceptInviteRequest acceptReq = new AcceptInviteRequest();
        acceptReq.setInviteCode("INV001");
        acceptReq.setInviteeId(2L);
        inviteService.accept(acceptReq);

        when(pointAccountRepository.findByUserId(1L)).thenReturn(Optional.empty());
        when(pointAccountRepository.save(any())).thenAnswer(inv -> {
            PointAccount a = inv.getArgument(0);
            return PointAccount.builder().id(1L).userId(a.getUserId())
                    .availablePoints(a.getAvailablePoints()).frozenPoints(0)
                    .totalEarned(a.getTotalEarned()).totalSpent(0).status("NORMAL").build();
        });
        when(pointRecordRepository.findByIdempotentKey(anyString())).thenReturn(Optional.empty());
        CreditPointsRequest creditReq = new CreditPointsRequest();
        creditReq.setUserId(1L);
        creditReq.setPoints(100L);
        creditReq.setBizType("TASK");
        creditReq.setBizId("1");
        creditReq.setIdempotentKey("pk1");
        pointService.credit(creditReq);

        PointAccount account = PointAccount.builder().id(1L).userId(1L).availablePoints(100)
                .frozenPoints(0).totalEarned(100).totalSpent(0).status("NORMAL").build();
        when(pointAccountRepository.findByUserId(1L)).thenReturn(Optional.of(account));
        DeductPointsRequest deductReq = new DeductPointsRequest();
        deductReq.setUserId(1L);
        deductReq.setPoints(30L);
        deductReq.setBizType("ORDER");
        deductReq.setBizId("1");
        deductReq.setIdempotentKey("pk2");
        pointService.deduct(deductReq);

        when(cacheGateway.tryMarkMqProcessed("e1")).thenReturn(true);
        when(taskRepository.findByTypeAndStatus(eq("ORDER"), anyString(), anyInt(), anyInt())).thenReturn(List.of());
        doNothing().when(growthApplicationService).adjustGrowth(any());
        when(rewardApplicationService.grant(any())).thenReturn(1L);
        inboundService.handleInbound("order.completed", "e1", java.util.Map.of("userId", 1L, "orderId", 100L));
        when(cacheGateway.tryMarkMqProcessed("e2")).thenReturn(false);
        inboundService.handleInbound("payment.success", "e2", java.util.Map.of("orderId", 1L));
    }

    @Test void taskCompleteMembershipLevelCouponUnlock() {
        LocalDateTime now = LocalDateTime.now();
        RewardApplicationService rewardApplicationService = mock(RewardApplicationService.class);
        TaskApplicationService taskSvc = new TaskApplicationService(taskRepository, taskRecordRepository,
                taskDomainService, rewardApplicationService, cacheGateway, outboxService, eventPublisher,
                statisticsProjectionService);

        Task task = Task.builder().id(5L).taskCode("TK1").targetValue(3)
                .status(TaskStatus.ONLINE).startAt(now.minusDays(1)).endAt(now.plusDays(1))
                .rewardType(RewardType.POINT).rewardValue("10").build();
        when(taskRepository.findById(5L)).thenReturn(Optional.of(task));
        TaskRecord record = TaskRecord.builder().id(20L).userId(1L).taskId(5L).progress(3)
                .status(TaskRecordStatus.COMPLETED).build();
        when(taskRecordRepository.findByUserAndTask(1L, 5L)).thenReturn(Optional.of(record));
        CompleteTaskRequest completeReq = new CompleteTaskRequest();
        completeReq.setUserId(1L);
        completeReq.setTaskId(5L);
        taskSvc.complete(completeReq);

        GrowthLevel level = GrowthLevel.create("GOLD", "Gold", 0, GrowthOwnerType.USER);
        when(growthLevelRepository.findByCode("GOLD", GrowthOwnerType.USER)).thenReturn(Optional.of(level));
        when(growthLevelRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        CreateMembershipLevelRequest clReq = new CreateMembershipLevelRequest();
        clReq.setLevelCode("GOLD");
        clReq.setLevelName("Gold");
        membershipService.createLevel(clReq);

        UpdateMembershipLevelRequest ulReq = new UpdateMembershipLevelRequest();
        ulReq.setLevelCode("GOLD");
        ulReq.setLevelName("Gold Plus");
        ulReq.setStatus("DISABLED");
        membershipService.updateLevel(ulReq);

        UserCoupon locked = UserCoupon.builder().id(100L).userId(1L).templateId(1L)
                .couponCode("CU001").status(CouponStatus.LOCKED).lockOrderId(200L)
                .claimedAt(now).expireAt(now.plusDays(7)).build();
        when(userCouponRepository.findById(100L)).thenReturn(Optional.of(locked));
        UnlockCouponRequest unlockReq = new UnlockCouponRequest();
        unlockReq.setUserCouponId(100L);
        unlockReq.setUserId(1L);
        couponService.unlock(unlockReq);
    }
}
