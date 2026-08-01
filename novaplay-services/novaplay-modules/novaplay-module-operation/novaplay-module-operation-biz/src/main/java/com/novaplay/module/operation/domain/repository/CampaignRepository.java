package com.novaplay.module.operation.domain.repository;

import com.novaplay.module.operation.domain.model.Campaign;
import java.util.List;
import java.util.Optional;

public interface CampaignRepository {
    Optional<Campaign> findById(Long id);
    Optional<Campaign> findByCode(String campaignCode);
    boolean existsByCode(String campaignCode);
    List<Campaign> findOnline(int offset, int limit);
    long countOnline();
    Campaign save(Campaign campaign);
    void update(Campaign campaign);
}
