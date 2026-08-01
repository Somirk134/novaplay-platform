package com.novaplay.module.governance.infrastructure.gateway;

import com.novaplay.module.governance.domain.gateway.UserGateway;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component("governanceUserGateway")
@Profile("standalone")
public class ReviewStubUserGateway implements UserGateway {

    @Override
    public boolean isActive(Long userId) {
        return true;
    }
}
