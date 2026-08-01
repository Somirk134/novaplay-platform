package com.novaplay.module.marketing.domain.repository;

import com.novaplay.module.marketing.domain.model.RewardRecord;

import java.util.List;
import java.util.Optional;

public interface RewardRecordRepository {

    Optional<RewardRecord> findById(Long id);

    Optional<RewardRecord> findByIdempotentKey(String idempotentKey);

    List<RewardRecord> findByUserId(Long userId, String rewardType, int offset, int limit);

    RewardRecord save(RewardRecord record);

    void update(RewardRecord record);
}
