package com.novaplay.module.marketing.domain.repository;

import com.novaplay.module.marketing.domain.model.CheckInRecord;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CheckInRecordRepository {

    Optional<CheckInRecord> findById(Long id);

    Optional<CheckInRecord> findByUserAndDate(Long userId, LocalDate checkinDate);

    Optional<CheckInRecord> findLatestByUserId(Long userId);

    List<CheckInRecord> findByUserId(Long userId, LocalDate from, LocalDate to, int offset, int limit);

    long countByUserId(Long userId, LocalDate from, LocalDate to);

    CheckInRecord save(CheckInRecord record);
}
