package com.novaplay.module.governance.infrastructure.gateway;

import com.novaplay.module.companion.api.CompanionApi;
import com.novaplay.module.governance.domain.gateway.CompanionGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component("governanceCompanionGateway")
@Profile("!standalone")
@RequiredArgsConstructor
public class ReviewCompanionGatewayImpl implements CompanionGateway {

    private final CompanionApi companionApi;

    @Override
    public boolean exists(Long companionId) {
        return companionApi.getCompanion(companionId).isPresent();
    }
}
