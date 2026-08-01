package com.novaplay.module.marketing.config;

import com.novaplay.module.marketing.domain.enums.GrowthOwnerType;
import com.novaplay.module.marketing.domain.enums.StatisticsDimension;
import com.novaplay.module.marketing.domain.model.*;
import com.novaplay.module.marketing.domain.repository.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Configuration
@Profile("standalone")
public class StandaloneMarketingPersistenceConfiguration {

    @Bean public CouponTemplateRepository marketingCouponTemplateRepository() {
        return new CouponTemplateRepository() {
            @Override public Optional<CouponTemplate> findById(Long id) { return Optional.empty(); }
            @Override public Optional<CouponTemplate> findByCode(String templateCode) { return Optional.empty(); }
            @Override public List<CouponTemplate> findByStatus(String status, int offset, int limit) { return List.of(); }
            @Override public long countByStatus(String status) { return 0L; }
            @Override public CouponTemplate save(CouponTemplate template) { return template; }
            @Override public void update(CouponTemplate template) { }
        };
    }

    @Bean public CouponIssueRepository marketingCouponIssueRepository() {
        return new CouponIssueRepository() {
            @Override public Optional<CouponIssue> findById(Long id) { return Optional.empty(); }
            @Override public Optional<CouponIssue> findByCode(String issueCode) { return Optional.empty(); }
            @Override public List<CouponIssue> findByTemplateId(Long templateId, String status, int offset, int limit) { return List.of(); }
            @Override public long countByTemplateId(Long templateId, String status) { return 0L; }
            @Override public List<CouponIssue> findByCampaignId(Long campaignId) { return List.of(); }
            @Override public CouponIssue save(CouponIssue issue) { return issue; }
            @Override public void update(CouponIssue issue) { }
        };
    }

    @Bean public UserCouponRepository marketingUserCouponRepository() {
        return new UserCouponRepository() {
            @Override public Optional<UserCoupon> findById(Long id) { return Optional.empty(); }
            @Override public Optional<UserCoupon> findByCode(String couponCode) { return Optional.empty(); }
            @Override public Optional<UserCoupon> findByRedeemIdempotentKey(String idempotentKey) { return Optional.empty(); }
            @Override public long countByUserAndIssue(Long userId, Long issueId) { return 0L; }
            @Override public long countByUserId(Long userId, String status) { return 0L; }
            @Override public List<UserCoupon> findByUserId(Long userId, String status, int offset, int limit) { return List.of(); }
            @Override public UserCoupon save(UserCoupon userCoupon) { return userCoupon; }
            @Override public void update(UserCoupon userCoupon) { }
        };
    }

    @Bean public MembershipRepository marketingMembershipRepository() {
        return new MembershipRepository() {
            @Override public Optional<Membership> findById(Long id) { return Optional.empty(); }
            @Override public Optional<Membership> findActiveByUserId(Long userId) { return Optional.empty(); }
            @Override public List<Membership> findByUserId(Long userId, int offset, int limit) { return List.of(); }
            @Override public long countByUserId(Long userId) { return 0L; }
            @Override public Membership save(Membership membership) { return membership; }
            @Override public void update(Membership membership) { }
        };
    }

    @Bean public GrowthLevelRepository marketingGrowthLevelRepository() {
        return new GrowthLevelRepository() {
            @Override public Optional<GrowthLevel> findById(Long id) { return Optional.empty(); }
            @Override public Optional<GrowthLevel> findByCode(String levelCode, GrowthOwnerType ownerType) { return Optional.empty(); }
            @Override public List<GrowthLevel> findByOwnerType(GrowthOwnerType ownerType) { return List.of(); }
            @Override public GrowthLevel save(GrowthLevel level) { return level; }
            @Override public void update(GrowthLevel level) { }
        };
    }

    @Bean public UserGrowthRepository marketingUserGrowthRepository() {
        return new UserGrowthRepository() {
            @Override public Optional<UserGrowth> findByUserId(Long userId, GrowthOwnerType ownerType) { return Optional.empty(); }
            @Override public UserGrowth save(UserGrowth userGrowth) { return userGrowth; }
            @Override public void update(UserGrowth userGrowth) { }
        };
    }

    @Bean public TaskRepository marketingTaskRepository() {
        return new TaskRepository() {
            @Override public Optional<Task> findById(Long id) { return Optional.empty(); }
            @Override public Optional<Task> findByCode(String taskCode) { return Optional.empty(); }
            @Override public List<Task> findByTypeAndStatus(String taskType, String status, int offset, int limit) { return List.of(); }
            @Override public long countByTypeAndStatus(String taskType, String status) { return 0L; }
            @Override public Task save(Task task) { return task; }
            @Override public void update(Task task) { }
        };
    }

    @Bean public TaskRecordRepository marketingTaskRecordRepository() {
        return new TaskRecordRepository() {
            @Override public Optional<TaskRecord> findById(Long id) { return Optional.empty(); }
            @Override public Optional<TaskRecord> findByUserAndTask(Long userId, Long taskId) { return Optional.empty(); }
            @Override public List<TaskRecord> findByUserId(Long userId, String status, int offset, int limit) { return List.of(); }
            @Override public long countByUserId(Long userId, String status) { return 0L; }
            @Override public TaskRecord save(TaskRecord record) { return record; }
            @Override public void update(TaskRecord record) { }
        };
    }

    @Bean public CheckInRecordRepository marketingCheckInRecordRepository() {
        return new CheckInRecordRepository() {
            @Override public Optional<CheckInRecord> findById(Long id) { return Optional.empty(); }
            @Override public Optional<CheckInRecord> findByUserAndDate(Long userId, LocalDate checkinDate) { return Optional.empty(); }
            @Override public Optional<CheckInRecord> findLatestByUserId(Long userId) { return Optional.empty(); }
            @Override public List<CheckInRecord> findByUserId(Long userId, LocalDate from, LocalDate to, int offset, int limit) { return List.of(); }
            @Override public long countByUserId(Long userId, LocalDate from, LocalDate to) { return 0L; }
            @Override public CheckInRecord save(CheckInRecord record) { return record; }
        };
    }

    @Bean public InviteRecordRepository marketingInviteRecordRepository() {
        return new InviteRecordRepository() {
            @Override public Optional<InviteRecord> findById(Long id) { return Optional.empty(); }
            @Override public Optional<InviteRecord> findByInviteCode(String inviteCode) { return Optional.empty(); }
            @Override public Optional<InviteRecord> findByInviteeId(Long inviteeId) { return Optional.empty(); }
            @Override public long countByInviterSince(Long inviterId, LocalDateTime since) { return 0L; }
            @Override public List<InviteRecord> findByInviterId(Long inviterId, String status, int offset, int limit) { return List.of(); }
            @Override public long countByInviterId(Long inviterId, String status) { return 0L; }
            @Override public InviteRecord save(InviteRecord record) { return record; }
            @Override public void update(InviteRecord record) { }
        };
    }

    @Bean public PointAccountRepository marketingPointAccountRepository() {
        return new PointAccountRepository() {
            @Override public Optional<PointAccount> findById(Long id) { return Optional.empty(); }
            @Override public Optional<PointAccount> findByUserId(Long userId) { return Optional.empty(); }
            @Override public PointAccount save(PointAccount account) { return account; }
            @Override public void update(PointAccount account) { }
        };
    }

    @Bean public PointRecordRepository marketingPointRecordRepository() {
        return new PointRecordRepository() {
            @Override public Optional<PointRecord> findById(Long id) { return Optional.empty(); }
            @Override public Optional<PointRecord> findByIdempotentKey(String idempotentKey) { return Optional.empty(); }
            @Override public List<PointRecord> findByUserId(Long userId, int offset, int limit) { return List.of(); }
            @Override public long countByUserId(Long userId) { return 0L; }
            @Override public PointRecord save(PointRecord record) { return record; }
        };
    }

    @Bean public RewardRecordRepository marketingRewardRecordRepository() {
        return new RewardRecordRepository() {
            @Override public Optional<RewardRecord> findById(Long id) { return Optional.empty(); }
            @Override public Optional<RewardRecord> findByIdempotentKey(String idempotentKey) { return Optional.empty(); }
            @Override public List<RewardRecord> findByUserId(Long userId, String rewardType, int offset, int limit) { return List.of(); }
            @Override public RewardRecord save(RewardRecord record) { return record; }
            @Override public void update(RewardRecord record) { }
        };
    }

    @Bean public MarketingStatisticsRepository marketingStatisticsRepository() {
        return new MarketingStatisticsRepository() {
            @Override public Optional<MarketingStatistics> findByKey(StatisticsDimension dimension, String statKey, String metricCode, LocalDate statDate) { return Optional.empty(); }
            @Override public List<MarketingStatistics> findByDimension(StatisticsDimension dimension, LocalDate statDate) { return List.of(); }
            @Override public MarketingStatistics save(MarketingStatistics statistics) { return statistics; }
            @Override public void update(MarketingStatistics statistics) { }
        };
    }

    @Bean public OutboxRepository marketingOutboxRepository() {
        return new OutboxRepository() {
            @Override public MarketingOutboxEvent save(MarketingOutboxEvent event) { return event; }
            @Override public void update(MarketingOutboxEvent event) { }
            @Override public List<MarketingOutboxEvent> findPending(LocalDateTime before, int limit) { return List.of(); }
        };
    }
}
