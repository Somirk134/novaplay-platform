package com.novaplay.module.governance.infrastructure.gateway;

import com.novaplay.module.governance.domain.gateway.StudioGateway;
import com.novaplay.module.studio.api.StudioApi;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component("governanceStudioGateway")
@Profile("!standalone")
@RequiredArgsConstructor
public class ReviewStudioGatewayImpl implements StudioGateway {

    private final StudioApi studioApi;

    @Override
    public boolean isActive(Long studioId) {
        return studioApi.isActive(studioId);
    }
}
