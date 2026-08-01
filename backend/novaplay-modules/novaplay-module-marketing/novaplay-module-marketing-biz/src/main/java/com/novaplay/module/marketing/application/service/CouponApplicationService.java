package com.novaplay.module.marketing.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.marketing.api.dto.*;
import com.novaplay.module.marketing.api.event.MarketingEventTopics;
import com.novaplay.module.marketing.application.assembler.MarketingAssembler;
import com.novaplay.module.marketing.domain.enums.CouponIssueStatus;
import com.novaplay.module.marketing.domain.enums.CouponTemplateStatus;
import com.novaplay.module.marketing.domain.enums.MarketingErrorCode;
import com.novaplay.module.marketing.domain.enums.ScopeType;
import com.novaplay.module.marketing.domain.enums.StatisticsDimension;
import com.novaplay.module.marketing.domain.enums.ValidType;
import com.novaplay.module.marketing.domain.event.CouponClaimedDomainEvent;
import com.novaplay.module.marketing.domain.event.CouponRedeemedDomainEvent;
import com.novaplay.module.marketing.domain.factory.CouponFactory;
import com.novaplay.module.marketing.domain.gateway.MarketingCacheGateway;
import com.novaplay.module.marketing.domain.model.CouponIssue;
import com.novaplay.module.marketing.domain.model.CouponTemplate;
import com.novaplay.module.marketing.domain.model.UserCoupon;
import com.novaplay.module.marketing.domain.repository.CouponIssueRepository;
import com.novaplay.module.marketing.domain.repository.CouponTemplateRepository;
import com.novaplay.module.marketing.domain.repository.UserCouponRepository;
import com.novaplay.module.marketing.domain.service.CouponDomainService;
import com.novaplay.module.marketing.domain.specification.CouponSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Profile("!standalone")
@RequiredArgsConstructor
public class CouponApplicationService {
    private static final String AGGREGATE_TEMPLATE = "CouponTemplate";
    private static final String AGGREGATE_ISSUE = "CouponIssue";
    private static final String AGGREGATE_USER_COUPON = "UserCoupon";

    private final CouponTemplateRepository templateRepository;
    private final CouponIssueRepository issueRepository;
    private final UserCouponRepository userCouponRepository;
    private final CouponDomainService couponDomainService;
    private final MarketingCacheGateway cacheGateway;
    private final OutboxApplicationService outboxService;
    private final DomainEventPublisher eventPublisher;
    private final StatisticsProjectionService statisticsProjectionService;

    @Transactional(rollbackFor = Exception.class)
    public Long createTemplate(CreateCouponTemplateRequest request) {
        CouponTemplate template = CouponFactory.createTemplate(
                request.getTemplateCode(), request.getTemplateName(), request.getCouponType(),
                request.getDiscountValue() == null ? 0L : request.getDiscountValue(),
                request.getThresholdAmount() == null ? 0L : request.getThresholdAmount(),
                request.getValidType(), request.getScopeType());
        if (request.getMaxDiscountAmount() != null || request.getValidDays() != null
                || request.getValidStartAt() != null || request.getValidEndAt() != null
                || request.getScopeIds() != null || request.getDescription() != null) {
            template.update(request.getTemplateName(),
                    request.getDiscountValue() == null ? 0L : request.getDiscountValue(),
                    request.getThresholdAmount() == null ? 0L : request.getThresholdAmount(),
                    request.getMaxDiscountAmount(),
                    request.getValidType() == null ? null : ValidType.from(request.getValidType()),
                    request.getValidDays(), request.getValidStartAt(), request.getValidEndAt(),
                    request.getScopeType() == null ? null : ScopeType.from(request.getScopeType()),
                    scopeIdsToJson(request.getScopeIds()), request.getDescription(), null);
        }
        template = templateRepository.save(template);
        publishTemplateChanged(template);
        return template.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateTemplate(UpdateCouponTemplateRequest request) {
        CouponTemplate template = couponDomainService.requireTemplate(request.getId());
        if (request.getTemplateName() != null || request.getDescription() != null) {
            template.update(request.getTemplateName(),
                    template.getDiscountValue(), template.getThresholdAmount(), template.getMaxDiscountAmount(),
                    template.getValidType(), template.getValidDays(), template.getValidStartAt(),
                    template.getValidEndAt(), template.getScopeType(), template.getScopeIds(),
                    request.getDescription(), template.getExtJson());
        }
        if (request.getStatus() != null) {
            CouponTemplateStatus status = CouponTemplateStatus.valueOf(request.getStatus());
            if (status == CouponTemplateStatus.ENABLED) template.enable();
            else if (status == CouponTemplateStatus.DISABLED) template.disable();
        }
        templateRepository.update(template);
        cacheGateway.evictCouponTemplate(template.getId());
        publishTemplateChanged(template);
    }

    @Transactional(rollbackFor = Exception.class)
    public Long createIssue(CreateCouponIssueRequest request) {
        couponDomainService.requireTemplate(request.getTemplateId());
        LocalDateTime now = LocalDateTime.now();
        CouponIssue issue = CouponIssue.builder()
                .issueCode(request.getIssueCode())
                .templateId(request.getTemplateId())
                .campaignId(request.getCampaignId())
                .channel(request.getChannel())
                .totalCount(request.getTotalCount() == null ? 0 : request.getTotalCount())
                .claimedCount(0)
                .remainingCount(request.getTotalCount() == null ? 0 : request.getTotalCount())
                .perUserLimit(request.getPerUserLimit() == null ? 1 : request.getPerUserLimit())
                .issueStartAt(request.getIssueStartAt() == null ? now : request.getIssueStartAt())
                .issueEndAt(request.getIssueEndAt() == null ? now.plusYears(1) : request.getIssueEndAt())
                .status(CouponIssueStatus.DRAFT)
                .build();
        issue.online();
        issue = issueRepository.save(issue);
        cacheGateway.initCouponStock(issue.getId(), issue.getTotalCount());
        Map<String, Object> payload = issuePayload(issue);
        outboxService.enqueue("CouponIssued", MarketingEventTopics.COUPON_ISSUED,
                AGGREGATE_ISSUE, String.valueOf(issue.getId()), payload);
        cacheGateway.evictCouponIssue(issue.getId());
        return issue.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void onlineIssue(Long issueId) {
        CouponIssue issue = couponDomainService.requireIssue(issueId);
        if (issue.getStatus() == CouponIssueStatus.ONLINE) {
            return;
        }
        issue.online();
        issueRepository.update(issue);
        Map<String, Object> payload = issuePayload(issue);
        outboxService.enqueue("CouponIssued", MarketingEventTopics.COUPON_ISSUED,
                AGGREGATE_ISSUE, String.valueOf(issue.getId()), payload);
        cacheGateway.evictCouponIssue(issue.getId());
        cacheGateway.evictCouponStock(issue.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public ClaimCouponResponse claim(ClaimCouponRequest request) {
        LocalDateTime now = LocalDateTime.now();
        CouponIssue issue = couponDomainService.requireIssue(request.getIssueId());
        CouponTemplate template = couponDomainService.requireTemplate(issue.getTemplateId());
        CouponSpecification.assertClaimable(issue, template, now);
        long claimed = userCouponRepository.countByUserAndIssue(request.getUserId(), request.getIssueId());
        CouponSpecification.assertPerUserLimit(claimed, issue.getPerUserLimit());

        if (!cacheGateway.tryDecrCouponStock(request.getIssueId())) {
            throw new BusinessException(MarketingErrorCode.COUPON_STOCK_INSUFFICIENT);
        }
        boolean dbStockClaimed = false;
        UserCoupon coupon;
        try {
            issue.claimStock();
            issueRepository.update(issue);
            dbStockClaimed = true;
            LocalDateTime expireAt = template.resolveExpireAt(now);
            coupon = CouponFactory.claimCoupon(request.getUserId(), template.getId(),
                    issue.getId(), now, expireAt);
            coupon = userCouponRepository.save(coupon);
        } catch (RuntimeException ex) {
            if (dbStockClaimed) {
                issue.releaseStock();
                issueRepository.update(issue);
            }
            cacheGateway.incrCouponStock(request.getIssueId());
            throw ex;
        }

        eventPublisher.publish(new CouponClaimedDomainEvent(coupon.getId(), coupon.getUserId(), issue.getId()));
        Map<String, Object> payload = new HashMap<>();
        payload.put("userCouponId", coupon.getId());
        payload.put("userId", coupon.getUserId());
        payload.put("issueId", issue.getId());
        payload.put("timestamp", now);
        outboxService.enqueue("CouponClaimed", MarketingEventTopics.COUPON_CLAIMED,
                AGGREGATE_USER_COUPON, String.valueOf(coupon.getId()), payload);
        statisticsProjectionService.increment(StatisticsDimension.COUPON, "issue:" + issue.getId(), "claimed", 1);
        statisticsProjectionService.increment(StatisticsDimension.COUPON, "template:" + template.getId(), "claimed", 1);
        cacheGateway.evictUserCoupons(request.getUserId());
        cacheGateway.evictCouponIssue(issue.getId());
        return MarketingAssembler.toClaimCouponResponse(coupon);
    }

    @Transactional(rollbackFor = Exception.class)
    public void lock(LockCouponRequest request) {
        cacheGateway.executeWithCouponLock(request.getUserCouponId(), () -> {
            lockInternal(request);
            return null;
        });
    }

    private void lockInternal(LockCouponRequest request) {
        LocalDateTime now = LocalDateTime.now();
        UserCoupon coupon = couponDomainService.requireUserCoupon(request.getUserCouponId());
        if (!Objects.equals(coupon.getUserId(), request.getUserId())) {
            throw new BusinessException(MarketingErrorCode.COUPON_NOT_APPLICABLE);
        }
        coupon.lock(request.getOrderId(), now);
        userCouponRepository.update(coupon);
        cacheGateway.evictUserCoupons(request.getUserId());
    }

    @Transactional(rollbackFor = Exception.class)
    public void unlock(UnlockCouponRequest request) {
        UserCoupon coupon = couponDomainService.requireUserCoupon(request.getUserCouponId());
        if (!Objects.equals(coupon.getUserId(), request.getUserId())) {
            throw new BusinessException(MarketingErrorCode.COUPON_NOT_APPLICABLE);
        }
        coupon.unlock();
        userCouponRepository.update(coupon);
        cacheGateway.evictUserCoupons(request.getUserId());
    }

    @Transactional(rollbackFor = Exception.class)
    public RedeemCouponResponse redeem(RedeemCouponRequest request) {
        return cacheGateway.executeWithCouponLock(request.getUserCouponId(), () -> redeemInternal(request));
    }

    private RedeemCouponResponse redeemInternal(RedeemCouponRequest request) {
        LocalDateTime now = LocalDateTime.now();
        UserCoupon coupon = couponDomainService.requireUserCoupon(request.getUserCouponId());
        if (!Objects.equals(coupon.getUserId(), request.getUserId())) {
            throw new BusinessException(MarketingErrorCode.COUPON_NOT_APPLICABLE);
        }
        CouponTemplate template = couponDomainService.requireTemplate(coupon.getTemplateId());
        long discount = request.getDiscountAmount() != null
                ? request.getDiscountAmount()
                : template.getDiscountValue();
        coupon.redeem(request.getOrderId(), discount, request.getIdempotentKey(), now);
        userCouponRepository.update(coupon);

        eventPublisher.publish(new CouponRedeemedDomainEvent(coupon.getId(), coupon.getUserId(),
                request.getOrderId(), discount));
        Map<String, Object> payload = new HashMap<>();
        payload.put("userCouponId", coupon.getId());
        payload.put("userId", coupon.getUserId());
        payload.put("orderId", request.getOrderId());
        payload.put("discountAmount", discount);
        payload.put("timestamp", now);
        outboxService.enqueue("CouponRedeemed", MarketingEventTopics.COUPON_REDEEMED,
                AGGREGATE_USER_COUPON, String.valueOf(coupon.getId()), payload);
        statisticsProjectionService.increment(StatisticsDimension.COUPON, "issue:" + coupon.getIssueId(), "redeemed", 1);
        statisticsProjectionService.increment(StatisticsDimension.COUPON, "template:" + coupon.getTemplateId(), "redeemed", 1);
        statisticsProjectionService.increment(StatisticsDimension.COUPON, "issue:" + coupon.getIssueId(), "total_discount", discount);
        cacheGateway.evictUserCoupons(request.getUserId());

        RedeemCouponResponse resp = new RedeemCouponResponse();
        resp.setUserCouponId(coupon.getId());
        resp.setOrderId(request.getOrderId());
        resp.setDiscountAmount(discount);
        return resp;
    }

    public DiscountPreviewDTO previewDiscount(PreviewCouponDiscountQuery query) {
        LocalDateTime now = LocalDateTime.now();
        UserCoupon coupon = couponDomainService.requireUserCoupon(query.getUserCouponId());
        if (!Objects.equals(coupon.getUserId(), query.getUserId())) {
            throw new BusinessException(MarketingErrorCode.COUPON_NOT_APPLICABLE);
        }
        CouponTemplate template = couponDomainService.requireTemplate(coupon.getTemplateId());
        DiscountPreviewDTO dto = new DiscountPreviewDTO();
        long orderAmount = query.getOrderAmount() == null ? 0L : query.getOrderAmount();
        Set<Long> gameIds = query.getGameId() == null ? Set.of() : Set.of(query.getGameId());
        Set<Long> companionIds = query.getCompanionId() == null ? Set.of() : Set.of(query.getCompanionId());
        try {
            CouponSpecification.assertApplicable(coupon, template, orderAmount, gameIds, companionIds, now);
            long discount = calculateDiscount(template, orderAmount);
            dto.setApplicable(true);
            dto.setDiscountAmount(discount);
            dto.setPayAmount(Math.max(0L, orderAmount - discount));
        } catch (BusinessException ex) {
            dto.setApplicable(false);
            dto.setReason(ex.getMessage());
            dto.setDiscountAmount(0L);
            dto.setPayAmount(orderAmount);
        }
        return dto;
    }

    private long calculateDiscount(CouponTemplate template, long orderAmount) {
        if (orderAmount <= 0) return 0L;
        return switch (template.getCouponType()) {
            case FULL_REDUCTION -> Math.min(template.getDiscountValue(), orderAmount);
            case DISCOUNT -> {
                long discount = orderAmount * template.getDiscountValue() / 100;
                if (template.getMaxDiscountAmount() != null) {
                    discount = Math.min(discount, template.getMaxDiscountAmount());
                }
                yield discount;
            }
            case FREE -> orderAmount;
        };
    }

    private void publishTemplateChanged(CouponTemplate template) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("templateId", template.getId());
        payload.put("status", template.getStatus().name());
        payload.put("timestamp", LocalDateTime.now());
        outboxService.enqueue("CouponTemplateChanged", MarketingEventTopics.COUPON_TEMPLATE_CHANGED,
                AGGREGATE_TEMPLATE, String.valueOf(template.getId()), payload);
    }

    private Map<String, Object> issuePayload(CouponIssue issue) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("issueId", issue.getId());
        payload.put("templateId", issue.getTemplateId());
        payload.put("timestamp", LocalDateTime.now());
        return payload;
    }

    private String scopeIdsToJson(java.util.List<Long> scopeIds) {
        if (scopeIds == null || scopeIds.isEmpty()) return null;
        return scopeIds.stream().map(String::valueOf).collect(Collectors.joining(","));
    }
}
