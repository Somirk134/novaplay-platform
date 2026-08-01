package com.novaplay.module.marketing.infrastructure.persistence.repository;

import com.novaplay.module.marketing.domain.enums.*;
import com.novaplay.module.marketing.domain.factory.*;
import com.novaplay.module.marketing.domain.model.*;
import com.novaplay.module.marketing.infrastructure.persistence.dataobject.*;
import com.novaplay.module.marketing.infrastructure.persistence.mapper.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RemainingRepositoryImplTest {

    @Mock private CouponTemplateMapper couponTemplateMapper;
    @Mock private CouponIssueMapper couponIssueMapper;
    @Mock private TaskMapper taskMapper;
    @Mock private TaskRecordMapper taskRecordMapper;
    @Mock private MembershipMapper membershipMapper;
    @Mock private GrowthLevelMapper growthLevelMapper;
    @Mock private CheckInRecordMapper checkInRecordMapper;
    @Mock private InviteRecordMapper inviteRecordMapper;
    @Mock private PointAccountMapper pointAccountMapper;
    @Mock private PointRecordMapper pointRecordMapper;
    @Mock private RewardRecordMapper rewardRecordMapper;

    CouponTemplateRepositoryImpl couponTemplateRepository;
    CouponIssueRepositoryImpl couponIssueRepository;
    TaskRepositoryImpl taskRepository;
    TaskRecordRepositoryImpl taskRecordRepository;
    MembershipRepositoryImpl membershipRepository;
    GrowthLevelRepositoryImpl growthLevelRepository;
    CheckInRecordRepositoryImpl checkInRecordRepository;
    InviteRecordRepositoryImpl inviteRecordRepository;
    PointAccountRepositoryImpl pointAccountRepository;
    PointRecordRepositoryImpl pointRecordRepository;
    RewardRecordRepositoryImpl rewardRecordRepository;

    @Test void couponTemplateAndIssue() {
        couponTemplateRepository = new CouponTemplateRepositoryImpl(couponTemplateMapper);
        couponIssueRepository = new CouponIssueRepositoryImpl(couponIssueMapper);
        CouponTemplateDO td = new CouponTemplateDO();
        td.setId(1L);
        td.setTemplateCode("T1");
        td.setTemplateName("n");
        td.setCouponType(CouponType.FULL_REDUCTION.name());
        td.setDiscountValue(100L);
        td.setThresholdAmount(0L);
        td.setValidType(ValidType.FIXED_DAYS.name());
        td.setScopeType(ScopeType.ALL.name());
        td.setStatus(CouponTemplateStatus.ENABLED.name());
        when(couponTemplateMapper.selectById(1L)).thenReturn(td);
        assertThat(couponTemplateRepository.findById(1L)).isPresent();
        when(couponTemplateMapper.selectOne(any())).thenReturn(td);
        assertThat(couponTemplateRepository.findByCode("T1")).isPresent();
        when(couponTemplateMapper.selectList(any())).thenReturn(List.of(td));
        assertThat(couponTemplateRepository.findByStatus("ENABLED", 0, 20)).hasSize(1);
        when(couponTemplateMapper.insert(any(CouponTemplateDO.class))).thenAnswer(inv -> { CouponTemplateDO d = inv.getArgument(0); d.setId(2L); return 1; });
        assertThat(couponTemplateRepository.save(CouponFactory.createTemplate("T2", "n", "FULL_REDUCTION", 10, 0, null, null)).getId()).isEqualTo(2L);
        couponTemplateRepository.update(CouponFactory.createTemplate("T1", "n", "FULL_REDUCTION", 10, 0, null, null));
        verify(couponTemplateMapper).updateById(any(CouponTemplateDO.class));

        CouponIssueDO id = new CouponIssueDO();
        id.setId(1L);
        id.setIssueCode("I1");
        id.setTemplateId(1L);
        id.setTotalCount(10);
        id.setClaimedCount(0);
        id.setRemainingCount(10);
        id.setPerUserLimit(1);
        id.setStatus(CouponIssueStatus.ONLINE.name());
        when(couponIssueMapper.selectById(1L)).thenReturn(id);
        assertThat(couponIssueRepository.findById(1L)).isPresent();
        when(couponIssueMapper.selectOne(any())).thenReturn(id);
        assertThat(couponIssueRepository.findByCode("I1")).isPresent();
        when(couponIssueMapper.selectList(any())).thenReturn(List.of(id));
        assertThat(couponIssueRepository.findByTemplateId(1L, null, 0, 20)).hasSize(1);
        assertThat(couponIssueRepository.findByCampaignId(1L)).hasSize(1);
    }

    @Test void taskMembershipGrowthCheckInInvitePointReward() {
        taskRepository = new TaskRepositoryImpl(taskMapper);
        taskRecordRepository = new TaskRecordRepositoryImpl(taskRecordMapper);
        membershipRepository = new MembershipRepositoryImpl(membershipMapper);
        growthLevelRepository = new GrowthLevelRepositoryImpl(growthLevelMapper);
        checkInRecordRepository = new CheckInRecordRepositoryImpl(checkInRecordMapper);
        inviteRecordRepository = new InviteRecordRepositoryImpl(inviteRecordMapper);
        pointAccountRepository = new PointAccountRepositoryImpl(pointAccountMapper);
        pointRecordRepository = new PointRecordRepositoryImpl(pointRecordMapper);
        rewardRecordRepository = new RewardRecordRepositoryImpl(rewardRecordMapper);
        TaskDO taskDO = new TaskDO();
        taskDO.setId(1L);
        taskDO.setTaskCode("TK");
        taskDO.setTaskName("task");
        taskDO.setTaskType("DAILY");
        taskDO.setTargetValue(3);
        taskDO.setRewardType(RewardType.POINT.name());
        taskDO.setStatus(TaskStatus.ONLINE.name());
        when(taskMapper.selectById(1L)).thenReturn(taskDO);
        assertThat(taskRepository.findById(1L)).isPresent();
        when(taskMapper.selectOne(any())).thenReturn(taskDO);
        assertThat(taskRepository.findByCode("TK")).isPresent();
        when(taskMapper.selectList(any())).thenReturn(List.of(taskDO));
        assertThat(taskRepository.findByTypeAndStatus("DAILY", "ONLINE", 0, 20)).hasSize(1);
        when(taskMapper.selectCount(any())).thenReturn(1L);
        assertThat(taskRepository.countByTypeAndStatus("DAILY", "ONLINE")).isEqualTo(1L);

        TaskRecordDO trd = new TaskRecordDO();
        trd.setId(1L);
        trd.setUserId(1L);
        trd.setTaskId(1L);
        trd.setProgress(0);
        trd.setStatus(TaskRecordStatus.IN_PROGRESS.name());
        when(taskRecordMapper.selectById(1L)).thenReturn(trd);
        assertThat(taskRecordRepository.findById(1L)).isPresent();
        when(taskRecordMapper.selectOne(any())).thenReturn(trd);
        assertThat(taskRecordRepository.findByUserAndTask(1L, 1L)).isPresent();
        when(taskRecordMapper.selectList(any())).thenReturn(List.of(trd));
        assertThat(taskRecordRepository.findByUserId(1L, null, 0, 20)).hasSize(1);
        when(taskRecordMapper.selectCount(any())).thenReturn(1L);
        assertThat(taskRecordRepository.countByUserId(1L, null)).isEqualTo(1L);

        MembershipDO md = new MembershipDO();
        md.setId(1L);
        md.setUserId(1L);
        md.setLevelCode("GOLD");
        md.setStatus(MembershipStatus.ACTIVE.name());
        when(membershipMapper.selectById(1L)).thenReturn(md);
        assertThat(membershipRepository.findById(1L)).isPresent();
        when(membershipMapper.selectOne(any())).thenReturn(md);
        assertThat(membershipRepository.findActiveByUserId(1L)).isPresent();
        when(membershipMapper.selectList(any())).thenReturn(List.of(md));
        assertThat(membershipRepository.findByUserId(1L, 0, 20)).hasSize(1);
        when(membershipMapper.selectCount(any())).thenReturn(1L);
        assertThat(membershipRepository.countByUserId(1L)).isEqualTo(1L);

        GrowthLevelDO ld = new GrowthLevelDO();
        ld.setId(1L);
        ld.setLevelCode("L1");
        ld.setLevelName("Level 1");
        ld.setMinGrowthValue(0);
        ld.setOwnerType(GrowthOwnerType.USER.name());
        ld.setStatus(GrowthLevelStatus.ENABLED.name());
        when(growthLevelMapper.selectById(1L)).thenReturn(ld);
        assertThat(growthLevelRepository.findById(1L)).isPresent();
        when(growthLevelMapper.selectOne(any())).thenReturn(ld);
        assertThat(growthLevelRepository.findByCode("L1", GrowthOwnerType.USER)).isPresent();
        when(growthLevelMapper.selectList(any())).thenReturn(List.of(ld));
        assertThat(growthLevelRepository.findByOwnerType(GrowthOwnerType.USER)).hasSize(1);

        CheckInRecordDO cid = new CheckInRecordDO();
        cid.setId(1L);
        cid.setUserId(1L);
        cid.setCheckinDate(LocalDate.now());
        cid.setContinuousDays(1);
        cid.setRewarded(0);
        when(checkInRecordMapper.selectById(1L)).thenReturn(cid);
        assertThat(checkInRecordRepository.findById(1L)).isPresent();
        when(checkInRecordMapper.selectOne(any())).thenReturn(cid);
        assertThat(checkInRecordRepository.findByUserAndDate(1L, LocalDate.now())).isPresent();
        when(checkInRecordMapper.selectList(any())).thenReturn(List.of(cid));
        assertThat(checkInRecordRepository.findLatestByUserId(1L)).isPresent();
        assertThat(checkInRecordRepository.findByUserId(1L, null, null, 0, 20)).hasSize(1);

        InviteRecordDO iid = new InviteRecordDO();
        iid.setId(1L);
        iid.setInviterId(1L);
        iid.setInviteCode("INV001");
        iid.setStatus(InviteStatus.PENDING.name());
        when(inviteRecordMapper.selectById(1L)).thenReturn(iid);
        assertThat(inviteRecordRepository.findById(1L)).isPresent();
        when(inviteRecordMapper.selectOne(any())).thenReturn(iid);
        assertThat(inviteRecordRepository.findByInviteCode("INV001")).isPresent();
        assertThat(inviteRecordRepository.findByInviteeId(2L)).isPresent();
        when(inviteRecordMapper.selectCount(any())).thenReturn(1L);
        assertThat(inviteRecordRepository.countByInviterSince(1L, LocalDateTime.now().minusDays(1))).isEqualTo(1L);
        when(inviteRecordMapper.selectList(any())).thenReturn(List.of(iid));
        assertThat(inviteRecordRepository.findByInviterId(1L, null, 0, 20)).hasSize(1);

        PointAccountDO pad = new PointAccountDO();
        pad.setId(1L);
        pad.setUserId(1L);
        pad.setAvailablePoints(100L);
        pad.setFrozenPoints(0L);
        pad.setStatus("NORMAL");
        when(pointAccountMapper.selectById(1L)).thenReturn(pad);
        assertThat(pointAccountRepository.findById(1L)).isPresent();
        when(pointAccountMapper.selectOne(any())).thenReturn(pad);
        assertThat(pointAccountRepository.findByUserId(1L)).isPresent();

        PointRecordDO prd = new PointRecordDO();
        prd.setId(1L);
        prd.setUserId(1L);
        prd.setChangeType(PointChangeType.EARN.name());
        prd.setPoints(10L);
        when(pointRecordMapper.selectById(1L)).thenReturn(prd);
        assertThat(pointRecordRepository.findById(1L)).isPresent();
        when(pointRecordMapper.selectOne(any())).thenReturn(prd);
        assertThat(pointRecordRepository.findByIdempotentKey("k1")).isPresent();
        when(pointRecordMapper.selectList(any())).thenReturn(List.of(prd));
        assertThat(pointRecordRepository.findByUserId(1L, 0, 20)).hasSize(1);

        RewardRecordDO rrd = new RewardRecordDO();
        rrd.setId(1L);
        rrd.setUserId(1L);
        rrd.setRewardType(RewardType.POINT.name());
        rrd.setStatus(RewardStatus.PENDING.name());
        when(rewardRecordMapper.selectById(1L)).thenReturn(rrd);
        assertThat(rewardRecordRepository.findById(1L)).isPresent();
        when(rewardRecordMapper.selectOne(any())).thenReturn(rrd);
        assertThat(rewardRecordRepository.findByIdempotentKey("rk1")).isPresent();
        when(rewardRecordMapper.selectList(any())).thenReturn(List.of(rrd));
        assertThat(rewardRecordRepository.findByUserId(1L, null, 0, 20)).hasSize(1);
    }
}
