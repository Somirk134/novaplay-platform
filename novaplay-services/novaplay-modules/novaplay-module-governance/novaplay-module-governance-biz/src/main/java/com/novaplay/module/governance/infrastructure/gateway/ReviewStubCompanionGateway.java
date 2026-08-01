package com.novaplay.module.governance.infrastructure.gateway;

import com.novaplay.module.governance.domain.gateway.CompanionGateway;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component("governanceCompanionGateway")
@Profile("standalone")
public class ReviewStubCompanionGateway implements CompanionGateway {

    @Override
    public boolean exists(Long companionId) {
        return true;
    }
}
