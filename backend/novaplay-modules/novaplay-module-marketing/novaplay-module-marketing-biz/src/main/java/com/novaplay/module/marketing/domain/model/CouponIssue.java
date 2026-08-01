package com.novaplay.module.marketing.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.marketing.domain.enums.CouponIssueStatus;
import com.novaplay.module.marketing.domain.enums.MarketingErrorCode;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CouponIssue {
    private Long id;
    private String issueCode;
    private Long templateId;
    private Long campaignId;
    private int totalCount;
    private int claimedCount;
    private int remainingCount;
    private int perUserLimit;
    private LocalDateTime issueStartAt;
    private LocalDateTime issueEndAt;
    private CouponIssueStatus status;
    private String channel;

    public static CouponIssue create(String issueCode, Long templateId, int totalCount, int perUserLimit,
                                     LocalDateTime issueStartAt, LocalDateTime issueEndAt) {
        return CouponIssue.builder()
                .issueCode(issueCode)
                .templateId(templateId)
                .totalCount(totalCount)
                .claimedCount(0)
                .remainingCount(totalCount)
                .perUserLimit(perUserLimit <= 0 ? 1 : perUserLimit)
                .issueStartAt(issueStartAt)
                .issueEndAt(issueEndAt)
                .status(CouponIssueStatus.DRAFT)
                .build();
    }

    public void online() {
        if (status != CouponIssueStatus.DRAFT && status != CouponIssueStatus.OFFLINE) {
            throw new BusinessException(MarketingErrorCode.COUPON_STATUS_INVALID);
        }
        status = CouponIssueStatus.ONLINE;
    }

    public void offline() {
        if (status != CouponIssueStatus.ONLINE) {
            throw new BusinessException(MarketingErrorCode.COUPON_STATUS_INVALID);
        }
        status = CouponIssueStatus.OFFLINE;
    }

    public void claimStock() {
        if (status != CouponIssueStatus.ONLINE) {
            throw new BusinessException(MarketingErrorCode.COUPON_STATUS_INVALID);
        }
        if (remainingCount <= 0) {
            throw new BusinessException(MarketingErrorCode.COUPON_STOCK_INSUFFICIENT);
        }
        remainingCount--;
        claimedCount++;
    }

    public void releaseStock() {
        if (claimedCount > 0) {
            claimedCount--;
        }
        remainingCount++;
    }

    public boolean isClaimable(LocalDateTime now) {
        return status == CouponIssueStatus.ONLINE
                && remainingCount > 0
                && !now.isBefore(issueStartAt)
                && !now.isAfter(issueEndAt);
    }
}
