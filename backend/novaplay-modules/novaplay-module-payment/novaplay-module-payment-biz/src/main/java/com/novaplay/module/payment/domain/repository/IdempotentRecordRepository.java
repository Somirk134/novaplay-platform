package com.novaplay.module.payment.domain.repository;

import com.novaplay.module.payment.domain.model.IdempotentRecord;

import java.util.Optional;

public interface IdempotentRecordRepository {

    Optional<IdempotentRecord> findByKey(String idempotentKey);

    IdempotentRecord save(IdempotentRecord record);
}
