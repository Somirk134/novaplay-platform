package com.novaplay.module.marketing.domain.repository;

import com.novaplay.module.marketing.domain.model.UserCoupon;

import java.util.List;
import java.util.Optional;

public interface UserCouponRepository {

    Optional<UserCoupon> findById(Long id);

    Optional<UserCoupon> findByCode(String couponCode);

    Optional<UserCoupon> findByRedeemIdempotentKey(String idempotentKey);

    long countByUserAndIssue(Long userId, Long issueId);

    long countByUserId(Long userId, String status);

    List<UserCoupon> findByUserId(Long userId, String status, int offset, int limit);

    UserCoupon save(UserCoupon userCoupon);

    void update(UserCoupon userCoupon);
}
