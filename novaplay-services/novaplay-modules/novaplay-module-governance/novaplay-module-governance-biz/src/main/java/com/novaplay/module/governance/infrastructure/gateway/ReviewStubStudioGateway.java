package com.novaplay.module.governance.infrastructure.gateway;

import com.novaplay.module.governance.domain.gateway.StudioGateway;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component("governanceStudioGateway")
@Profile("standalone")
public class ReviewStubStudioGateway implements StudioGateway {

    @Override
    public boolean isActive(Long studioId) {
        return true;
    }
}
