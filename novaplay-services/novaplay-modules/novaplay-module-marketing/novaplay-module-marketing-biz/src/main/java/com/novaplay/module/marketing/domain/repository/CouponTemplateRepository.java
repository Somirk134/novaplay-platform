package com.novaplay.module.marketing.domain.repository;

import com.novaplay.module.marketing.domain.model.CouponTemplate;

import java.util.List;
import java.util.Optional;

public interface CouponTemplateRepository {

    Optional<CouponTemplate> findById(Long id);

    Optional<CouponTemplate> findByCode(String templateCode);

    List<CouponTemplate> findByStatus(String status, int offset, int limit);

    long countByStatus(String status);

    CouponTemplate save(CouponTemplate template);

    void update(CouponTemplate template);
}
