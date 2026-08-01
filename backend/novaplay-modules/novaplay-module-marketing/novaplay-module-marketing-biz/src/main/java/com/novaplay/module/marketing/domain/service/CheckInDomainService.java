package com.novaplay.module.marketing.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.marketing.domain.enums.MarketingErrorCode;
import com.novaplay.module.marketing.domain.model.CheckInRecord;
import com.novaplay.module.marketing.domain.repository.CheckInRecordRepository;

import java.time.LocalDate;
import java.util.Optional;

public class CheckInDomainService {
    private final CheckInRecordRepository checkInRecordRepository;

    public CheckInDomainService(CheckInRecordRepository checkInRecordRepository) {
        this.checkInRecordRepository = checkInRecordRepository;
    }

    public CheckInRecord require(Long id) {
        return checkInRecordRepository.findById(id)
                .orElseThrow(() -> new BusinessException(MarketingErrorCode.CHECKIN_ALREADY_DONE));
    }

    public Optional<CheckInRecord> findByUserAndDate(Long userId, LocalDate date) {
        return checkInRecordRepository.findByUserAndDate(userId, date);
    }

    public void assertNotCheckedInToday(Long userId, LocalDate date) {
        checkInRecordRepository.findByUserAndDate(userId, date).ifPresent(r -> {
            throw new BusinessException(MarketingErrorCode.CHECKIN_ALREADY_DONE);
        });
    }
}
