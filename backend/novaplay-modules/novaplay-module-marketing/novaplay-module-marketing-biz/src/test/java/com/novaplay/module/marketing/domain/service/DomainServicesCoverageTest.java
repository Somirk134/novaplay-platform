package com.novaplay.module.marketing.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.marketing.domain.enums.GrowthOwnerType;
import com.novaplay.module.marketing.domain.factory.CouponFactory;
import com.novaplay.module.marketing.domain.model.*;
import com.novaplay.module.marketing.domain.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DomainServicesCoverageTest {
    @Mock CouponTemplateRepository templateRepository;
    @Mock CouponIssueRepository issueRepository;
    @Mock UserCouponRepository userCouponRepository;
    @Mock MembershipRepository membershipRepository;
    @Mock TaskRepository taskRepository;
    @Mock TaskRecordRepository taskRecordRepository;
    @Mock CheckInRecordRepository checkInRecordRepository;
    @Mock InviteRecordRepository inviteRecordRepository;
    @Mock PointAccountRepository pointAccountRepository;
    @Mock PointRecordRepository pointRecordRepository;
    @Mock RewardRecordRepository rewardRecordRepository;
    @Mock GrowthLevelRepository growthLevelRepository;
    @Mock UserGrowthRepository userGrowthRepository;

    @Test void requireAndFind() {
        assertThrows(BusinessException.class, () ->
                new CouponDomainService(templateRepository, issueRepository, userCouponRepository).requireTemplate(1L));
        CouponTemplate template = CouponFactory.createTemplate("T", "n", "FULL_REDUCTION", 10, 0, null, null);
        when(templateRepository.findById(2L)).thenReturn(Optional.of(template));
        assertSame(template, new CouponDomainService(templateRepository, issueRepository, userCouponRepository).requireTemplate(2L));
        when(templateRepository.findByCode("T")).thenReturn(Optional.of(template));
        assertSame(template, new CouponDomainService(templateRepository, issueRepository, userCouponRepository).requireTemplateByCode("T"));

        assertThrows(BusinessException.class, () ->
                new CouponDomainService(templateRepository, issueRepository, userCouponRepository).requireIssue(1L));
        assertThrows(BusinessException.class, () ->
                new CouponDomainService(templateRepository, issueRepository, userCouponRepository).requireUserCoupon(1L));

        assertThrows(BusinessException.class, () -> new MembershipDomainService(membershipRepository).require(1L));
        assertTrue(new MembershipDomainService(membershipRepository).findActive(1L).isEmpty());

        assertThrows(BusinessException.class, () ->
                new TaskDomainService(taskRepository, taskRecordRepository).requireTask(1L));
        assertThrows(BusinessException.class, () ->
                new TaskDomainService(taskRepository, taskRecordRepository).requireTaskByCode("X"));
        assertThrows(BusinessException.class, () ->
                new TaskDomainService(taskRepository, taskRecordRepository).requireRecord(1L));

        assertThrows(BusinessException.class, () -> new CheckInDomainService(checkInRecordRepository).require(1L));
        assertTrue(new CheckInDomainService(checkInRecordRepository).findByUserAndDate(1L, LocalDate.now()).isEmpty());

        assertThrows(BusinessException.class, () -> new InviteDomainService(inviteRecordRepository).require(1L));
        assertThrows(BusinessException.class, () -> new InviteDomainService(inviteRecordRepository).requireByCode("X"));

        assertThrows(BusinessException.class, () -> new PointDomainService(pointAccountRepository, pointRecordRepository).requireAccount(1L));
        assertTrue(new PointDomainService(pointAccountRepository, pointRecordRepository).findAccount(1L).isEmpty());

        assertThrows(BusinessException.class, () -> new RewardDomainService(rewardRecordRepository).require(1L));

        assertThrows(BusinessException.class, () ->
                new GrowthDomainService(growthLevelRepository, userGrowthRepository).requireLevel("L1", GrowthOwnerType.USER));
        assertTrue(new GrowthDomainService(growthLevelRepository, userGrowthRepository)
                .findUserGrowth(1L, GrowthOwnerType.USER).isEmpty());
        assertThrows(BusinessException.class, () ->
                new GrowthDomainService(growthLevelRepository, userGrowthRepository).requireUserGrowth(1L, GrowthOwnerType.USER));
    }
}
