package com.novaplay.module.marketing.application.assembler;

import cn.hutool.json.JSONUtil;
import com.novaplay.module.marketing.api.dto.*;
import com.novaplay.module.marketing.domain.model.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public final class MarketingAssembler {
    private MarketingAssembler() {}

    public static UserCouponDTO toUserCouponDTO(UserCoupon coupon) {
        if (coupon == null) return null;
        UserCouponDTO dto = new UserCouponDTO();
        dto.setId(coupon.getId());
        dto.setUserId(coupon.getUserId());
        dto.setTemplateId(coupon.getTemplateId());
        dto.setIssueId(coupon.getIssueId());
        dto.setCouponCode(coupon.getCouponCode());
        dto.setStatus(coupon.getStatus().name());
        dto.setClaimedAt(coupon.getClaimedAt());
        dto.setExpireAt(coupon.getExpireAt());
        dto.setDiscountAmount(coupon.getDiscountAmount());
        return dto;
    }

    public static CouponTemplateDTO toCouponTemplateDTO(CouponTemplate template) {
        if (template == null) return null;
        CouponTemplateDTO dto = new CouponTemplateDTO();
        dto.setId(template.getId());
        dto.setTemplateCode(template.getTemplateCode());
        dto.setTemplateName(template.getTemplateName());
        dto.setCouponType(template.getCouponType().name());
        dto.setStatus(template.getStatus().name());
        return dto;
    }

    public static CouponIssueDTO toCouponIssueDTO(CouponIssue issue) {
        if (issue == null) return null;
        CouponIssueDTO dto = new CouponIssueDTO();
        dto.setId(issue.getId());
        dto.setIssueCode(issue.getIssueCode());
        dto.setTemplateId(issue.getTemplateId());
        dto.setTotalCount(issue.getTotalCount());
        dto.setRemainingCount(issue.getRemainingCount());
        dto.setStatus(issue.getStatus().name());
        return dto;
    }

    public static ClaimCouponResponse toClaimCouponResponse(UserCoupon coupon) {
        ClaimCouponResponse resp = new ClaimCouponResponse();
        resp.setUserCouponId(coupon.getId());
        resp.setCouponCode(coupon.getCouponCode());
        resp.setExpireAt(coupon.getExpireAt());
        return resp;
    }

    public static MembershipDTO toMembershipDTO(Membership membership) {
        if (membership == null) return null;
        MembershipDTO dto = new MembershipDTO();
        dto.setId(membership.getId());
        dto.setUserId(membership.getUserId());
        dto.setLevelCode(membership.getLevelCode());
        dto.setStatus(membership.getStatus().name());
        dto.setStartAt(membership.getStartAt());
        dto.setEndAt(membership.getEndAt());
        dto.setAutoRenew(membership.isAutoRenew());
        return dto;
    }

    public static MembershipLevelDTO toMembershipLevelDTO(GrowthLevel level) {
        if (level == null) return null;
        MembershipLevelDTO dto = new MembershipLevelDTO();
        dto.setLevelCode(level.getLevelCode());
        dto.setLevelName(level.getLevelName());
        dto.setPrivilegesJson(parsePrivileges(level.getPrivilegesJson()));
        dto.setSortOrder(level.getSortOrder());
        return dto;
    }

    public static GrowthLevelDTO toGrowthLevelDTO(GrowthLevel level) {
        if (level == null) return null;
        GrowthLevelDTO dto = new GrowthLevelDTO();
        dto.setLevelCode(level.getLevelCode());
        dto.setLevelName(level.getLevelName());
        dto.setMinGrowthValue(level.getMinGrowthValue());
        dto.setMaxGrowthValue(level.getMaxGrowthValue());
        dto.setSortOrder(level.getSortOrder());
        return dto;
    }

    public static UserGrowthDTO toUserGrowthDTO(UserGrowth growth) {
        if (growth == null) return null;
        UserGrowthDTO dto = new UserGrowthDTO();
        dto.setUserId(growth.getUserId());
        dto.setGrowthValue(growth.getGrowthValue());
        dto.setLevelCode(growth.getLevelCode());
        return dto;
    }

    public static TaskDTO toTaskDTO(Task task) {
        if (task == null) return null;
        TaskDTO dto = new TaskDTO();
        dto.setId(task.getId());
        dto.setTaskCode(task.getTaskCode());
        dto.setTaskName(task.getTaskName());
        dto.setTaskType(task.getTaskType());
        dto.setTargetValue(task.getTargetValue());
        dto.setRewardType(task.getRewardType().name());
        dto.setStatus(task.getStatus().name());
        return dto;
    }

    public static TaskRecordDTO toTaskRecordDTO(TaskRecord record) {
        if (record == null) return null;
        TaskRecordDTO dto = new TaskRecordDTO();
        dto.setId(record.getId());
        dto.setUserId(record.getUserId());
        dto.setTaskId(record.getTaskId());
        dto.setProgress(record.getProgress());
        dto.setStatus(record.getStatus().name());
        dto.setCompletedAt(record.getCompletedAt());
        return dto;
    }

    public static TaskProgressDTO toTaskProgressDTO(TaskRecord record, Task task) {
        TaskProgressDTO dto = new TaskProgressDTO();
        dto.setUserId(record.getUserId());
        dto.setTaskId(record.getTaskId());
        dto.setProgress(record.getProgress());
        dto.setTargetValue(task == null ? null : task.getTargetValue());
        dto.setStatus(record.getStatus().name());
        dto.setCompleted(record.getProgress() >= (task == null ? Integer.MAX_VALUE : task.getTargetValue()));
        return dto;
    }

    public static CheckInStatusDTO toCheckInStatusDTO(boolean checkedInToday, int streak, java.time.LocalDate lastDate) {
        CheckInStatusDTO dto = new CheckInStatusDTO();
        dto.setCheckedInToday(checkedInToday);
        dto.setContinuousDays(streak);
        dto.setLastCheckInDate(lastDate);
        return dto;
    }

    public static CheckInResponse toCheckInResponse(CheckInRecord record, boolean rewarded) {
        CheckInResponse resp = new CheckInResponse();
        resp.setContinuousDays(record.getContinuousDays());
        resp.setRewarded(rewarded);
        if (record.getRewardType() != null) resp.setRewardType(record.getRewardType().name());
        resp.setRewardValue(record.getRewardValue());
        return resp;
    }

    public static CheckInRecordDTO toCheckInRecordDTO(CheckInRecord record) {
        if (record == null) return null;
        CheckInRecordDTO dto = new CheckInRecordDTO();
        dto.setId(record.getId());
        dto.setUserId(record.getUserId());
        dto.setCheckinDate(record.getCheckinDate());
        dto.setContinuousDays(record.getContinuousDays());
        return dto;
    }

    public static InviteRecordDTO toInviteRecordDTO(InviteRecord record) {
        if (record == null) return null;
        InviteRecordDTO dto = new InviteRecordDTO();
        dto.setId(record.getId());
        dto.setInviterId(record.getInviterId());
        dto.setInviteeId(record.getInviteeId());
        dto.setInviteCode(record.getInviteCode());
        dto.setStatus(record.getStatus().name());
        dto.setInvitedAt(record.getInvitedAt());
        dto.setAcceptedAt(record.getAcceptedAt());
        return dto;
    }

    public static PointAccountDTO toPointAccountDTO(PointAccount account) {
        if (account == null) return null;
        PointAccountDTO dto = new PointAccountDTO();
        dto.setUserId(account.getUserId());
        dto.setAvailablePoints(account.getAvailablePoints());
        dto.setFrozenPoints(account.getFrozenPoints());
        dto.setStatus(account.getStatus());
        return dto;
    }

    public static PointRecordDTO toPointRecordDTO(PointRecord record) {
        if (record == null) return null;
        PointRecordDTO dto = new PointRecordDTO();
        dto.setId(record.getId());
        dto.setChangeType(record.getChangeType().name());
        dto.setPoints(record.getPoints());
        dto.setBalanceAfter(record.getBalanceAfter());
        dto.setBizType(record.getBizType());
        return dto;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> parsePrivileges(String json) {
        if (json == null || json.isBlank()) return Collections.emptyMap();
        return JSONUtil.toBean(json, Map.class);
    }
}
