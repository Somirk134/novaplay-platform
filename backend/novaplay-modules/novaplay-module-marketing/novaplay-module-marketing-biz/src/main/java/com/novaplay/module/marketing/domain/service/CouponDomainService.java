package com.novaplay.module.marketing.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.marketing.domain.enums.MarketingErrorCode;
import com.novaplay.module.marketing.domain.model.CouponIssue;
import com.novaplay.module.marketing.domain.model.CouponTemplate;
import com.novaplay.module.marketing.domain.model.UserCoupon;
import com.novaplay.module.marketing.domain.repository.CouponIssueRepository;
import com.novaplay.module.marketing.domain.repository.CouponTemplateRepository;
import com.novaplay.module.marketing.domain.repository.UserCouponRepository;

import java.util.Optional;

public class CouponDomainService {
    private final CouponTemplateRepository templateRepository;
    private final CouponIssueRepository issueRepository;
    private final UserCouponRepository userCouponRepository;

    public CouponDomainService(CouponTemplateRepository templateRepository,
                               CouponIssueRepository issueRepository,
                               UserCouponRepository userCouponRepository) {
        this.templateRepository = templateRepository;
        this.issueRepository = issueRepository;
        this.userCouponRepository = userCouponRepository;
    }

    public CouponTemplate requireTemplate(Long id) {
        return templateRepository.findById(id)
                .orElseThrow(() -> new BusinessException(MarketingErrorCode.COUPON_NOT_FOUND));
    }

    public CouponTemplate requireTemplateByCode(String code) {
        return templateRepository.findByCode(code)
                .orElseThrow(() -> new BusinessException(MarketingErrorCode.COUPON_NOT_FOUND));
    }

    public CouponIssue requireIssue(Long id) {
        return issueRepository.findById(id)
                .orElseThrow(() -> new BusinessException(MarketingErrorCode.COUPON_NOT_FOUND));
    }

    public UserCoupon requireUserCoupon(Long id) {
        return userCouponRepository.findById(id)
                .orElseThrow(() -> new BusinessException(MarketingErrorCode.COUPON_NOT_FOUND));
    }

    public Optional<UserCoupon> findUserCoupon(Long id) {
        return userCouponRepository.findById(id);
    }
}
