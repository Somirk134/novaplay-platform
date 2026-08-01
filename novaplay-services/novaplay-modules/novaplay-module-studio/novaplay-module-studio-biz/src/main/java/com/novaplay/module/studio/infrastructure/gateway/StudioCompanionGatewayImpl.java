package com.novaplay.module.studio.infrastructure.gateway;

import com.novaplay.module.companion.api.CompanionApi;
import com.novaplay.module.studio.domain.gateway.CompanionGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component("studioCompanionGateway")
@RequiredArgsConstructor
public class StudioCompanionGatewayImpl implements CompanionGateway {

    private final CompanionApi companionApi;

    @Override
    public boolean isCertified(Long companionId) {
        return companionApi.isCertified(companionId);
    }

    @Override
    public Long getUserId(Long companionId) {
        return companionApi.getCompanion(companionId).map(c -> c.getUserId()).orElse(null);
    }

    @Override
    public Long getCompanionIdByUserId(Long userId) {
        return companionApi.getCompanionByUserId(userId).map(c -> c.getCompanionId()).orElse(null);
    }

    @Override
    public String getCompanionNo(Long companionId) {
        return companionApi.getCompanion(companionId).map(c -> c.getCompanionNo()).orElse(null);
    }
}
