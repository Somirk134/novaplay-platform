package com.novaplay.module.operation.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.operation.domain.enums.OperationErrorCode;
import com.novaplay.module.operation.domain.model.Banner;
import com.novaplay.module.operation.domain.repository.BannerRepository;

public class BannerDomainService {
    private final BannerRepository bannerRepository;

    public BannerDomainService(BannerRepository bannerRepository) {
        this.bannerRepository = bannerRepository;
    }

    public Banner require(Long id) {
        return bannerRepository.findById(id).orElseThrow(() -> new BusinessException(OperationErrorCode.BANNER_NOT_FOUND));
    }

}
