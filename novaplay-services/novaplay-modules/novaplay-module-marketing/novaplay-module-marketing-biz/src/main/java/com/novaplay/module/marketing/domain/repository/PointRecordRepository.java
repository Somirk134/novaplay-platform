package com.novaplay.module.marketing.domain.repository;

import com.novaplay.module.marketing.domain.model.PointRecord;

import java.util.List;
import java.util.Optional;

public interface PointRecordRepository {

    Optional<PointRecord> findById(Long id);

    Optional<PointRecord> findByIdempotentKey(String idempotentKey);

    List<PointRecord> findByUserId(Long userId, int offset, int limit);

    long countByUserId(Long userId);

    PointRecord save(PointRecord record);
}
