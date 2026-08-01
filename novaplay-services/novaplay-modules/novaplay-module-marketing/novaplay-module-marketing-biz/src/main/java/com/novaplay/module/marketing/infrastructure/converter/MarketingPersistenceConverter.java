package com.novaplay.module.marketing.infrastructure.converter;

import com.novaplay.module.marketing.domain.enums.*;
import com.novaplay.module.marketing.domain.model.*;
import com.novaplay.module.marketing.infrastructure.persistence.dataobject.*;

public final class MarketingPersistenceConverter {
    private MarketingPersistenceConverter() {}

    public static CouponTemplateDO toCouponTemplateDO(CouponTemplate m) {
        if (m == null) return null;
        CouponTemplateDO d = new CouponTemplateDO();
        d.setId(m.getId());
        d.setTemplateCode(m.getTemplateCode());
        d.setTemplateName(m.getTemplateName());
        d.setCouponType(m.getCouponType().name());
        d.setDiscountValue(m.getDiscountValue());
        d.setThresholdAmount(m.getThresholdAmount());
        d.setMaxDiscountAmount(m.getMaxDiscountAmount());
        d.setValidType(m.getValidType().name());
        d.setValidDays(m.getValidDays());
        d.setValidStartAt(m.getValidStartAt());
        d.setValidEndAt(m.getValidEndAt());
        d.setScopeType(m.getScopeType().name());
        d.setScopeIds(m.getScopeIds());
        d.setStatus(m.getStatus().name());
        d.setDescription(m.getDescription());
        d.setExtJson(m.getExtJson());
        return d;
    }

    public static CouponTemplate toCouponTemplate(CouponTemplateDO d) {
        if (d == null) return null;
        return CouponTemplate.builder()
                .id(d.getId()).templateCode(d.getTemplateCode()).templateName(d.getTemplateName())
                .couponType(CouponType.from(d.getCouponType()))
                .discountValue(nz(d.getDiscountValue())).thresholdAmount(nz(d.getThresholdAmount()))
                .maxDiscountAmount(d.getMaxDiscountAmount())
                .validType(ValidType.from(d.getValidType())).validDays(d.getValidDays())
                .validStartAt(d.getValidStartAt()).validEndAt(d.getValidEndAt())
                .scopeType(ScopeType.from(d.getScopeType())).scopeIds(d.getScopeIds())
                .status(CouponTemplateStatus.from(d.getStatus()))
                .description(d.getDescription()).extJson(d.getExtJson()).build();
    }

    public static CouponIssueDO toCouponIssueDO(CouponIssue m) {
        if (m == null) return null;
        CouponIssueDO d = new CouponIssueDO();
        d.setId(m.getId());
        d.setIssueCode(m.getIssueCode());
        d.setTemplateId(m.getTemplateId());
        d.setCampaignId(m.getCampaignId());
        d.setTotalCount(m.getTotalCount());
        d.setClaimedCount(m.getClaimedCount());
        d.setRemainingCount(m.getRemainingCount());
        d.setPerUserLimit(m.getPerUserLimit());
        d.setIssueStartAt(m.getIssueStartAt());
        d.setIssueEndAt(m.getIssueEndAt());
        d.setStatus(m.getStatus().name());
        d.setChannel(m.getChannel());
        return d;
    }

    public static CouponIssue toCouponIssue(CouponIssueDO d) {
        if (d == null) return null;
        return CouponIssue.builder()
                .id(d.getId()).issueCode(d.getIssueCode()).templateId(d.getTemplateId())
                .campaignId(d.getCampaignId())
                .totalCount(ni(d.getTotalCount())).claimedCount(ni(d.getClaimedCount()))
                .remainingCount(ni(d.getRemainingCount())).perUserLimit(ni(d.getPerUserLimit()))
                .issueStartAt(d.getIssueStartAt()).issueEndAt(d.getIssueEndAt())
                .status(CouponIssueStatus.from(d.getStatus())).channel(d.getChannel()).build();
    }

    public static UserCouponDO toUserCouponDO(UserCoupon m) {
        if (m == null) return null;
        UserCouponDO d = new UserCouponDO();
        d.setId(m.getId());
        d.setUserId(m.getUserId());
        d.setTemplateId(m.getTemplateId());
        d.setIssueId(m.getIssueId());
        d.setCouponCode(m.getCouponCode());
        d.setStatus(m.getStatus().name());
        d.setClaimedAt(m.getClaimedAt());
        d.setExpireAt(m.getExpireAt());
        d.setLockedAt(m.getLockedAt());
        d.setLockOrderId(m.getLockOrderId());
        d.setUsedAt(m.getUsedAt());
        d.setUsedOrderId(m.getUsedOrderId());
        d.setDiscountAmount(m.getDiscountAmount());
        d.setRedeemIdempotentKey(m.getRedeemIdempotentKey());
        return d;
    }

    public static UserCoupon toUserCoupon(UserCouponDO d) {
        if (d == null) return null;
        return UserCoupon.builder()
                .id(d.getId()).userId(d.getUserId()).templateId(d.getTemplateId()).issueId(d.getIssueId())
                .couponCode(d.getCouponCode()).status(CouponStatus.from(d.getStatus()))
                .claimedAt(d.getClaimedAt()).expireAt(d.getExpireAt()).lockedAt(d.getLockedAt())
                .lockOrderId(d.getLockOrderId()).usedAt(d.getUsedAt()).usedOrderId(d.getUsedOrderId())
                .discountAmount(d.getDiscountAmount()).redeemIdempotentKey(d.getRedeemIdempotentKey()).build();
    }

    public static MembershipDO toMembershipDO(Membership m) {
        if (m == null) return null;
        MembershipDO d = new MembershipDO();
        d.setId(m.getId());
        d.setUserId(m.getUserId());
        d.setLevelCode(m.getLevelCode());
        d.setStatus(m.getStatus().name());
        d.setStartAt(m.getStartAt());
        d.setEndAt(m.getEndAt());
        d.setAutoRenew(m.isAutoRenew() ? 1 : 0);
        d.setPrivilegesSnapshot(m.getPrivilegesSnapshot());
        d.setSourceOrderNo(m.getSourceOrderNo());
        return d;
    }

    public static Membership toMembership(MembershipDO d) {
        if (d == null) return null;
        return Membership.builder()
                .id(d.getId()).userId(d.getUserId()).levelCode(d.getLevelCode())
                .status(MembershipStatus.from(d.getStatus()))
                .startAt(d.getStartAt()).endAt(d.getEndAt())
                .autoRenew(d.getAutoRenew() != null && d.getAutoRenew() == 1)
                .privilegesSnapshot(d.getPrivilegesSnapshot()).sourceOrderNo(d.getSourceOrderNo()).build();
    }

    public static GrowthLevelDO toGrowthLevelDO(GrowthLevel m) {
        if (m == null) return null;
        GrowthLevelDO d = new GrowthLevelDO();
        d.setId(m.getId());
        d.setLevelCode(m.getLevelCode());
        d.setLevelName(m.getLevelName());
        d.setMinGrowthValue(m.getMinGrowthValue());
        d.setMaxGrowthValue(m.getMaxGrowthValue());
        d.setOwnerType(m.getOwnerType().name());
        d.setPrivilegesJson(m.getPrivilegesJson());
        d.setSortOrder(m.getSortOrder());
        d.setStatus(m.getStatus().name());
        return d;
    }

    public static GrowthLevel toGrowthLevel(GrowthLevelDO d) {
        if (d == null) return null;
        return GrowthLevel.builder()
                .id(d.getId()).levelCode(d.getLevelCode()).levelName(d.getLevelName())
                .minGrowthValue(ni(d.getMinGrowthValue())).maxGrowthValue(d.getMaxGrowthValue())
                .ownerType(GrowthOwnerType.from(d.getOwnerType())).privilegesJson(d.getPrivilegesJson())
                .sortOrder(ni(d.getSortOrder())).status(GrowthLevelStatus.from(d.getStatus())).build();
    }

    public static UserGrowthDO toUserGrowthDO(UserGrowth m) {
        if (m == null) return null;
        UserGrowthDO d = new UserGrowthDO();
        d.setId(m.getId());
        d.setUserId(m.getUserId());
        d.setOwnerType(m.getOwnerType().name());
        d.setGrowthValue(m.getGrowthValue());
        d.setLevelCode(m.getLevelCode());
        return d;
    }

    public static UserGrowth toUserGrowth(UserGrowthDO d) {
        if (d == null) return null;
        return UserGrowth.builder()
                .id(d.getId()).userId(d.getUserId()).ownerType(GrowthOwnerType.from(d.getOwnerType()))
                .growthValue(ni(d.getGrowthValue())).levelCode(d.getLevelCode())
                .updatedAt(d.getUpdateTime()).build();
    }

    public static TaskDO toTaskDO(Task m) {
        if (m == null) return null;
        TaskDO d = new TaskDO();
        d.setId(m.getId());
        d.setTaskCode(m.getTaskCode());
        d.setTaskName(m.getTaskName());
        d.setTaskType(m.getTaskType());
        d.setTargetValue(m.getTargetValue());
        d.setRewardType(m.getRewardType().name());
        d.setRewardValue(m.getRewardValue());
        d.setStartAt(m.getStartAt());
        d.setEndAt(m.getEndAt());
        d.setStatus(m.getStatus().name());
        d.setDailyLimit(m.getDailyLimit());
        return d;
    }

    public static Task toTask(TaskDO d) {
        if (d == null) return null;
        return Task.builder()
                .id(d.getId()).taskCode(d.getTaskCode()).taskName(d.getTaskName()).taskType(d.getTaskType())
                .targetValue(ni(d.getTargetValue())).rewardType(RewardType.from(d.getRewardType()))
                .rewardValue(d.getRewardValue()).startAt(d.getStartAt()).endAt(d.getEndAt())
                .status(TaskStatus.from(d.getStatus())).dailyLimit(d.getDailyLimit()).build();
    }

    public static TaskRecordDO toTaskRecordDO(TaskRecord m) {
        if (m == null) return null;
        TaskRecordDO d = new TaskRecordDO();
        d.setId(m.getId());
        d.setUserId(m.getUserId());
        d.setTaskId(m.getTaskId());
        d.setProgress(m.getProgress());
        d.setStatus(m.getStatus().name());
        d.setCompletedAt(m.getCompletedAt());
        d.setRewardedAt(m.getRewardedAt());
        return d;
    }

    public static TaskRecord toTaskRecord(TaskRecordDO d) {
        if (d == null) return null;
        return TaskRecord.builder()
                .id(d.getId()).userId(d.getUserId()).taskId(d.getTaskId())
                .progress(ni(d.getProgress())).status(TaskRecordStatus.from(d.getStatus()))
                .completedAt(d.getCompletedAt()).rewardedAt(d.getRewardedAt()).build();
    }

    public static CheckInRecordDO toCheckInRecordDO(CheckInRecord m) {
        if (m == null) return null;
        CheckInRecordDO d = new CheckInRecordDO();
        d.setId(m.getId());
        d.setUserId(m.getUserId());
        d.setCheckinDate(m.getCheckinDate());
        d.setContinuousDays(m.getContinuousDays());
        d.setRewardType(m.getRewardType() == null ? null : m.getRewardType().name());
        d.setRewardValue(m.getRewardValue());
        d.setRewarded(m.getRewardStatus() == CheckInRewardStatus.GRANTED ? 1 : 0);
        return d;
    }

    public static CheckInRecord toCheckInRecord(CheckInRecordDO d) {
        if (d == null) return null;
        CheckInRewardStatus rewardStatus = d.getRewarded() != null && d.getRewarded() == 1
                ? CheckInRewardStatus.GRANTED : CheckInRewardStatus.PENDING;
        return CheckInRecord.builder()
                .id(d.getId()).userId(d.getUserId()).checkinDate(d.getCheckinDate())
                .continuousDays(ni(d.getContinuousDays()))
                .rewardType(d.getRewardType() == null ? null : RewardType.from(d.getRewardType()))
                .rewardValue(d.getRewardValue()).rewardStatus(rewardStatus).build();
    }

    public static InviteRecordDO toInviteRecordDO(InviteRecord m) {
        if (m == null) return null;
        InviteRecordDO d = new InviteRecordDO();
        d.setId(m.getId());
        d.setInviterId(m.getInviterId());
        d.setInviteeId(m.getInviteeId());
        d.setInviteCode(m.getInviteCode());
        d.setChannel(m.getChannel());
        d.setStatus(m.getStatus().name());
        d.setInvitedAt(m.getInvitedAt());
        d.setAcceptedAt(m.getAcceptedAt());
        d.setRewardStatus(m.getRewardStatus().name());
        return d;
    }

    public static InviteRecord toInviteRecord(InviteRecordDO d) {
        if (d == null) return null;
        return InviteRecord.builder()
                .id(d.getId()).inviterId(d.getInviterId()).inviteeId(d.getInviteeId())
                .inviteCode(d.getInviteCode()).channel(d.getChannel()).status(InviteStatus.from(d.getStatus()))
                .invitedAt(d.getInvitedAt()).acceptedAt(d.getAcceptedAt())
                .rewardStatus(RewardStatus.from(d.getRewardStatus())).build();
    }

    public static PointAccountDO toPointAccountDO(PointAccount m) {
        if (m == null) return null;
        PointAccountDO d = new PointAccountDO();
        d.setId(m.getId());
        d.setUserId(m.getUserId());
        d.setAvailablePoints(m.getAvailablePoints());
        d.setFrozenPoints(m.getFrozenPoints());
        d.setTotalEarned(m.getTotalEarned());
        d.setTotalSpent(m.getTotalSpent());
        d.setStatus(m.getStatus());
        return d;
    }

    public static PointAccount toPointAccount(PointAccountDO d) {
        if (d == null) return null;
        return PointAccount.builder()
                .id(d.getId()).userId(d.getUserId())
                .availablePoints(nz(d.getAvailablePoints())).frozenPoints(nz(d.getFrozenPoints()))
                .totalEarned(nz(d.getTotalEarned())).totalSpent(nz(d.getTotalSpent()))
                .status(d.getStatus()).build();
    }

    public static PointRecordDO toPointRecordDO(PointRecord m) {
        if (m == null) return null;
        PointRecordDO d = new PointRecordDO();
        d.setId(m.getId());
        d.setAccountId(m.getAccountId());
        d.setUserId(m.getUserId());
        d.setChangeType(m.getChangeType().name());
        d.setPoints(m.getPoints());
        d.setBalanceAfter(m.getBalanceAfter());
        d.setBizType(m.getBizType());
        d.setBizId(m.getBizId());
        d.setExpireAt(m.getExpireAt());
        d.setIdempotentKey(m.getIdempotentKey());
        return d;
    }

    public static PointRecord toPointRecord(PointRecordDO d) {
        if (d == null) return null;
        return PointRecord.builder()
                .id(d.getId()).accountId(d.getAccountId()).userId(d.getUserId())
                .changeType(PointChangeType.from(d.getChangeType()))
                .points(nz(d.getPoints())).balanceAfter(nz(d.getBalanceAfter()))
                .bizType(d.getBizType()).bizId(d.getBizId()).expireAt(d.getExpireAt())
                .idempotentKey(d.getIdempotentKey()).build();
    }

    public static RewardRecordDO toRewardRecordDO(RewardRecord m) {
        if (m == null) return null;
        RewardRecordDO d = new RewardRecordDO();
        d.setId(m.getId());
        d.setUserId(m.getUserId());
        d.setRewardType(m.getRewardType().name());
        d.setRewardSource(m.getRewardSource().name());
        d.setSourceId(m.getSourceId());
        d.setRewardPayload(m.getRewardPayload());
        d.setStatus(m.getStatus().name());
        d.setIdempotentKey(m.getIdempotentKey());
        return d;
    }

    public static RewardRecord toRewardRecord(RewardRecordDO d) {
        if (d == null) return null;
        return RewardRecord.builder()
                .id(d.getId()).userId(d.getUserId())
                .rewardType(RewardType.from(d.getRewardType()))
                .rewardSource(RewardSource.from(d.getRewardSource()))
                .sourceId(d.getSourceId()).rewardPayload(d.getRewardPayload())
                .status(RewardStatus.from(d.getStatus())).idempotentKey(d.getIdempotentKey()).build();
    }

    public static MarketingStatisticsDO toStatisticsDO(MarketingStatistics m) {
        if (m == null) return null;
        MarketingStatisticsDO d = new MarketingStatisticsDO();
        d.setId(m.getId());
        d.setStatDimension(m.getStatDimension().name());
        d.setStatKey(m.getStatKey());
        d.setMetricCode(m.getMetricCode());
        d.setMetricValue(m.getMetricValue());
        d.setStatDate(m.getStatDate());
        return d;
    }

    public static MarketingStatistics toStatistics(MarketingStatisticsDO d) {
        if (d == null) return null;
        return MarketingStatistics.builder()
                .id(d.getId()).statDimension(StatisticsDimension.from(d.getStatDimension()))
                .statKey(d.getStatKey()).metricCode(d.getMetricCode())
                .metricValue(nz(d.getMetricValue())).statDate(d.getStatDate()).build();
    }

    public static MarketingOutboxEventDO toOutboxDO(MarketingOutboxEvent e) {
        if (e == null) return null;
        MarketingOutboxEventDO d = new MarketingOutboxEventDO();
        d.setId(e.getId());
        d.setEventId(e.getEventId());
        d.setAggregateType(e.getAggregateType());
        d.setAggregateId(e.getAggregateId());
        d.setEventType(e.getEventType());
        d.setRoutingKey(e.getRoutingKey());
        d.setPayload(e.getPayload());
        d.setStatus(e.getStatus().name());
        d.setRetryCount(e.getRetryCount());
        d.setNextRetryAt(e.getNextRetryAt());
        d.setSentAt(e.getSentAt());
        d.setLastError(e.getLastError());
        return d;
    }

    public static MarketingOutboxEvent toOutbox(MarketingOutboxEventDO d) {
        if (d == null) return null;
        return MarketingOutboxEvent.builder()
                .id(d.getId()).eventId(d.getEventId()).aggregateType(d.getAggregateType())
                .aggregateId(d.getAggregateId()).eventType(d.getEventType())
                .routingKey(d.getRoutingKey()).payload(d.getPayload())
                .status(OutboxStatus.from(d.getStatus()))
                .retryCount(d.getRetryCount() == null ? 0 : d.getRetryCount())
                .nextRetryAt(d.getNextRetryAt()).sentAt(d.getSentAt()).lastError(d.getLastError()).build();
    }

    private static long nz(Long v) { return v == null ? 0L : v; }
    private static int ni(Integer v) { return v == null ? 0 : v; }
}
