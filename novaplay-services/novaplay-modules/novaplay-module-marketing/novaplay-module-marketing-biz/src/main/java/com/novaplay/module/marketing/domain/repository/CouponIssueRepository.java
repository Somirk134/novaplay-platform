package com.novaplay.module.marketing.domain.repository;

import com.novaplay.module.marketing.domain.model.CouponIssue;

import java.util.List;
import java.util.Optional;

public interface CouponIssueRepository {

    Optional<CouponIssue> findById(Long id);

    Optional<CouponIssue> findByCode(String issueCode);

    List<CouponIssue> findByTemplateId(Long templateId, String status, int offset, int limit);

    long countByTemplateId(Long templateId, String status);

    List<CouponIssue> findByCampaignId(Long campaignId);

    CouponIssue save(CouponIssue issue);

    void update(CouponIssue issue);
}
