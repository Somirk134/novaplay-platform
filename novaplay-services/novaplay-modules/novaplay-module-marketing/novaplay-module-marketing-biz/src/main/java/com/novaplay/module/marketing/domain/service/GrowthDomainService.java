package com.novaplay.module.marketing.domain.service;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.marketing.domain.enums.GrowthOwnerType;
import com.novaplay.module.marketing.domain.enums.MarketingErrorCode;
import com.novaplay.module.marketing.domain.model.GrowthLevel;
import com.novaplay.module.marketing.domain.model.UserGrowth;
import com.novaplay.module.marketing.domain.repository.GrowthLevelRepository;
import com.novaplay.module.marketing.domain.repository.UserGrowthRepository;

import java.util.Optional;

public class GrowthDomainService {
    private final GrowthLevelRepository growthLevelRepository;
    private final UserGrowthRepository userGrowthRepository;

    public GrowthDomainService(GrowthLevelRepository growthLevelRepository,
                               UserGrowthRepository userGrowthRepository) {
        this.growthLevelRepository = growthLevelRepository;
        this.userGrowthRepository = userGrowthRepository;
    }

    public GrowthLevel requireLevel(String levelCode, GrowthOwnerType ownerType) {
        return growthLevelRepository.findByCode(levelCode, ownerType)
                .orElseThrow(() -> new BusinessException(MarketingErrorCode.COUPON_NOT_FOUND));
    }

    public Optional<UserGrowth> findUserGrowth(Long userId, GrowthOwnerType ownerType) {
        return userGrowthRepository.findByUserId(userId, ownerType);
    }

    public UserGrowth requireUserGrowth(Long userId, GrowthOwnerType ownerType) {
        return userGrowthRepository.findByUserId(userId, ownerType)
                .orElseThrow(() -> new BusinessException(MarketingErrorCode.COUPON_NOT_FOUND));
    }
}
