package com.novaplay.module.operation.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.domain.enums.OperationErrorCode;
import com.novaplay.module.operation.domain.model.Announcement;
import com.novaplay.module.operation.domain.repository.AnnouncementRepository;

public class AnnouncementDomainService {
    private final AnnouncementRepository announcementRepository;

    public AnnouncementDomainService(AnnouncementRepository announcementRepository) {
        this.announcementRepository = announcementRepository;
    }

    public Announcement require(Long id) {
        return announcementRepository.findById(id).orElseThrow(() -> new BusinessException(OperationErrorCode.ANNOUNCEMENT_NOT_FOUND));
    }
    public void assertPinLimit(String category, int max) {
        if (announcementRepository.countPinned(category) >= max) {
            throw new BusinessException(OperationErrorCode.PIN_LIMIT_EXCEEDED);
        }
    }

}
