package com.novaplay.module.marketing.application.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.marketing.api.dto.*;
import com.novaplay.module.marketing.domain.enums.*;
import com.novaplay.module.marketing.domain.factory.*;
import com.novaplay.module.marketing.domain.model.*;
import com.novaplay.module.marketing.domain.repository.*;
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
class MarketingQueryApplicationServiceTest {
    @Mock UserCouponRepository userCouponRepository;
    @Mock CouponTemplateRepository couponTemplateRepository;
    @Mock CouponIssueRepository couponIssueRepository;
    @Mock MembershipRepository membershipRepository;
    @Mock GrowthLevelRepository growthLevelRepository;
    @Mock UserGrowthRepository userGrowthRepository;
    @Mock TaskRepository taskRepository;
    @Mock TaskRecordRepository taskRecordRepository;
    @Mock CheckInRecordRepository checkInRecordRepository;
    @Mock InviteRecordRepository inviteRecordRepository;
    @Mock PointAccountRepository pointAccountRepository;
    @Mock PointRecordRepository pointRecordRepository;
    @Mock CouponApplicationService couponApplicationService;

    MarketingQueryApplicationService queryService;

    @BeforeEach void setUp() {
        queryService = new MarketingQueryApplicationService(userCouponRepository, couponTemplateRepository,
                couponIssueRepository, membershipRepository, growthLevelRepository, userGrowthRepository,
                taskRepository, taskRecordRepository, checkInRecordRepository, inviteRecordRepository,
                pointAccountRepository, pointRecordRepository, couponApplicationService);
    }

    @Test void queryAll() {
        LocalDateTime now = LocalDateTime.now();
        UserCoupon coupon = UserCoupon.builder().id(1L).userId(1L).templateId(1L).issueId(1L)
                .couponCode("CU001").status(CouponStatus.AVAILABLE).claimedAt(now).expireAt(now.plusDays(7)).build();
        when(userCouponRepository.findByUserId(1L, null, 0, 20)).thenReturn(List.of(coupon));
        when(userCouponRepository.countByUserId(1L, null)).thenReturn(1L);
        ListUserCouponsQuery lq = new ListUserCouponsQuery();
        lq.setUserId(1L);
        assertEquals(1, queryService.listUserCoupons(lq).getTotal());
        assertEquals(1, queryService.listUserCouponsForApi(lq).size());

        when(userCouponRepository.findById(1L)).thenReturn(Optional.of(coupon));
        assertNotNull(queryService.getUserCoupon(1L, 1L));
        assertThrows(BusinessException.class, () -> queryService.getUserCoupon(1L, 99L));

        CouponTemplate template = CouponFactory.createTemplate("T", "n", "FULL_REDUCTION", 10, 0, null, null);
        when(couponTemplateRepository.findById(1L)).thenReturn(Optional.of(template));
        GetCouponTemplateQuery ctq = new GetCouponTemplateQuery();
        ctq.setTemplateId(1L);
        assertNotNull(queryService.getCouponTemplate(ctq));

        CouponIssue issue = CouponIssue.create("I", 1L, 10, 1, now.minusDays(1), now.plusDays(1));
        when(couponIssueRepository.findById(1L)).thenReturn(Optional.of(issue));
        GetCouponIssueQuery ciq = new GetCouponIssueQuery();
        ciq.setIssueId(1L);
        assertNotNull(queryService.getCouponIssue(ciq));

        when(couponApplicationService.previewDiscount(any())).thenReturn(new DiscountPreviewDTO());
        assertNotNull(queryService.previewCouponDiscount(new PreviewCouponDiscountQuery()));

        Membership membership = MembershipFactory.grantActive(1L, "GOLD", now, now.plusYears(1), "{}", null, now);
        when(membershipRepository.findActiveByUserId(1L)).thenReturn(Optional.of(membership));
        GetUserMembershipQuery mq = new GetUserMembershipQuery();
        mq.setUserId(1L);
        assertNotNull(queryService.getUserMembership(mq));

        GrowthLevel level = GrowthLevel.create("L1", "Level 1", 0, GrowthOwnerType.USER);
        when(growthLevelRepository.findByOwnerType(GrowthOwnerType.USER)).thenReturn(List.of(level));
        assertEquals(1, queryService.listMembershipLevels().size());
        assertEquals(1, queryService.listGrowthLevels().size());

        UserGrowth growth = UserGrowth.create(1L, GrowthOwnerType.USER, "L1", now);
        when(userGrowthRepository.findByUserId(1L, GrowthOwnerType.USER)).thenReturn(Optional.of(growth));
        GetUserGrowthQuery ugq = new GetUserGrowthQuery();
        ugq.setUserId(1L);
        assertNotNull(queryService.getUserGrowth(ugq));
        when(userGrowthRepository.findByUserId(2L, GrowthOwnerType.USER)).thenReturn(Optional.empty());
        ugq.setUserId(2L);
        assertNotNull(queryService.getUserGrowth(ugq));

        Task task = TaskFactory.create("TK", "task", "DAILY", 3, "POINT", "10");
        when(taskRepository.findByTypeAndStatus(any(), any(), anyInt(), anyInt())).thenReturn(List.of(task));
        when(taskRepository.countByTypeAndStatus(any(), any())).thenReturn(1L);
        assertEquals(1, queryService.listTasks(new ListTasksQuery()).getTotal());
        assertEquals(1, queryService.listTasksForApi(new ListTasksQuery()).size());

        TaskRecord record = TaskFactory.startRecord(1L, 10L);
        when(taskRecordRepository.findByUserId(1L, null, 0, 20)).thenReturn(List.of(record));
        when(taskRecordRepository.countByUserId(1L, null)).thenReturn(1L);
        assertEquals(1, queryService.listUserTaskRecords(new ListUserTaskRecordsQuery() {{ setUserId(1L); }}).getTotal());
        assertEquals(1, queryService.listUserTaskRecordsForApi(new ListUserTaskRecordsQuery() {{ setUserId(1L); }}).size());

        CheckInRecord checkIn = CheckInFactory.checkIn(1L, LocalDate.now(), 3);
        when(checkInRecordRepository.findLatestByUserId(1L)).thenReturn(Optional.of(checkIn));
        assertTrue(queryService.getCheckInStatus(new GetCheckInStatusQuery() {{ setUserId(1L); }}).getCheckedInToday());
        when(checkInRecordRepository.findLatestByUserId(2L)).thenReturn(Optional.empty());
        assertFalse(queryService.getCheckInStatus(new GetCheckInStatusQuery() {{ setUserId(2L); }}).getCheckedInToday());

        InviteRecord invite = InviteFactory.create(1L, "APP", now);
        when(inviteRecordRepository.findByInviterId(1L, null, 0, 20)).thenReturn(List.of(invite));
        when(inviteRecordRepository.countByInviterId(1L, null)).thenReturn(1L);
        assertEquals(1, queryService.listInviteRecords(new ListInviteRecordsQuery() {{ setInviterId(1L); }}).getTotal());

        PointAccount account = PointFactory.createAccount(1L);
        when(pointAccountRepository.findByUserId(1L)).thenReturn(Optional.of(account));
        assertNotNull(queryService.getPointAccount(new GetPointAccountQuery() {{ setUserId(1L); }}));

        PointRecord pointRecord = PointFactory.createRecord(1L, 1L, "EARN", 10, 10, "TASK", "1", "k1");
        when(pointRecordRepository.findByUserId(1L, 0, 20)).thenReturn(List.of(pointRecord));
        when(pointRecordRepository.countByUserId(1L)).thenReturn(1L);
        assertEquals(1, queryService.listPointRecords(new ListPointRecordsQuery() {{ setUserId(1L); }}).getTotal());

        when(couponTemplateRepository.findByStatus(null, 0, 20)).thenReturn(List.of(template));
        when(couponTemplateRepository.countByStatus(null)).thenReturn(1L);
        assertEquals(1, queryService.listCouponTemplates(new ListCouponTemplatesQuery()).getTotal());

        when(couponIssueRepository.findByTemplateId(1L, null, 0, 20)).thenReturn(List.of(issue));
        when(couponIssueRepository.countByTemplateId(1L, null)).thenReturn(1L);
        ListCouponIssuesQuery liq = new ListCouponIssuesQuery();
        liq.setTemplateId(1L);
        assertEquals(1, queryService.listCouponIssues(liq).getTotal());

        when(membershipRepository.findByUserId(1L, 0, 20)).thenReturn(List.of(membership));
        when(membershipRepository.countByUserId(1L)).thenReturn(1L);
        assertEquals(1, queryService.listMemberships(new ListMembershipsQuery() {{ setUserId(1L); }}).getTotal());

        when(checkInRecordRepository.findByUserId(1L, null, null, 0, 20)).thenReturn(List.of(checkIn));
        when(checkInRecordRepository.countByUserId(1L, null, null)).thenReturn(1L);
        assertEquals(1, queryService.listCheckInRecords(new ListCheckInRecordsQuery() {{ setUserId(1L); }}).getTotal());
    }
}
