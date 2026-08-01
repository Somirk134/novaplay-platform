package com.novaplay.module.marketing.application.service;

import cn.hutool.json.JSONUtil;
import com.novaplay.module.marketing.api.dto.GrantMembershipRequest;
import com.novaplay.module.marketing.api.dto.GrantRewardRequest;
import com.novaplay.module.marketing.domain.enums.RewardType;
import com.novaplay.module.marketing.domain.factory.RewardFactory;
import com.novaplay.module.marketing.domain.model.RewardRecord;
import com.novaplay.module.marketing.domain.repository.RewardRecordRepository;
import com.novaplay.module.marketing.domain.service.RewardDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class RewardApplicationService {
    private final RewardRecordRepository rewardRecordRepository;
    private final RewardDomainService rewardDomainService;
    private final @Lazy PointApplicationService pointApplicationService;
    private final @Lazy GrowthApplicationService growthApplicationService;
    private final @Lazy MembershipApplicationService membershipApplicationService;
    private final @Lazy CouponApplicationService couponApplicationService;

    @Transactional(rollbackFor = Exception.class)
    public Long grant(GrantRewardRequest request) {
        rewardDomainService.assertIdempotentKeyAvailable(request.getIdempotentKey());
        String payloadJson = request.getRewardPayload() == null ? null : JSONUtil.toJsonStr(request.getRewardPayload());
        RewardRecord record = RewardFactory.create(request.getUserId(), request.getRewardType(),
                request.getRewardSource(), request.getSourceId(), payloadJson, request.getIdempotentKey());
        record = rewardRecordRepository.save(record);
        try {
            dispatch(request);
            record.markSuccess();
        } catch (RuntimeException ex) {
            record.markFailed();
            rewardRecordRepository.update(record);
            throw ex;
        }
        rewardRecordRepository.update(record);
        return record.getId();
    }

    private void dispatch(GrantRewardRequest request) {
        RewardType type = RewardType.from(request.getRewardType());
        Map<String, Object> payload = request.getRewardPayload();
        switch (type) {
            case POINT -> {
                com.novaplay.module.marketing.api.dto.CreditPointsRequest credit = new com.novaplay.module.marketing.api.dto.CreditPointsRequest();
                credit.setUserId(request.getUserId());
                credit.setPoints(asLong(payload, "points", 0L));
                credit.setBizType(request.getRewardSource());
                credit.setBizId(request.getSourceId());
                credit.setIdempotentKey(request.getIdempotentKey());
                pointApplicationService.credit(credit);
            }
            case GROWTH -> {
                com.novaplay.module.marketing.api.dto.AdjustGrowthRequest growth = new com.novaplay.module.marketing.api.dto.AdjustGrowthRequest();
                growth.setUserId(request.getUserId());
                growth.setDelta(asInt(payload, "delta", 0));
                growth.setEventType(request.getRewardSource());
                growth.setBizId(request.getSourceId());
                growth.setIdempotentKey(request.getIdempotentKey());
                growthApplicationService.adjustGrowth(growth);
            }
            case MEMBERSHIP -> {
                GrantMembershipRequest membership = new GrantMembershipRequest();
                membership.setUserId(request.getUserId());
                membership.setLevelCode(asString(payload, "levelCode"));
                membership.setSourceOrderNo(request.getSourceId());
                membershipApplicationService.grant(membership);
            }
            case COUPON -> {
                if (payload != null && payload.get("issueId") != null) {
                    com.novaplay.module.marketing.api.dto.ClaimCouponRequest claim = new com.novaplay.module.marketing.api.dto.ClaimCouponRequest();
                    claim.setUserId(request.getUserId());
                    claim.setIssueId(asLong(payload, "issueId", null));
                    couponApplicationService.claim(claim);
                }
            }
            default -> { }
        }
    }

    private long asLong(Map<String, Object> payload, String key, Long defaultValue) {
        if (payload == null || payload.get(key) == null) return defaultValue == null ? 0L : defaultValue;
        Object v = payload.get(key);
        if (v instanceof Number n) return n.longValue();
        return Long.parseLong(v.toString());
    }

    private int asInt(Map<String, Object> payload, String key, int defaultValue) {
        if (payload == null || payload.get(key) == null) return defaultValue;
        Object v = payload.get(key);
        if (v instanceof Number n) return n.intValue();
        return Integer.parseInt(v.toString());
    }

    private String asString(Map<String, Object> payload, String key) {
        if (payload == null || payload.get(key) == null) return null;
        return payload.get(key).toString();
    }
}
