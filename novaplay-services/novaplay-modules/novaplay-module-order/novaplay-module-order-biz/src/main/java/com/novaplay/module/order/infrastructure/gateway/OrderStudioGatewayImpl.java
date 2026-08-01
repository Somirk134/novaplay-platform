package com.novaplay.module.order.infrastructure.gateway;

import com.novaplay.module.order.domain.gateway.StudioGateway;
import com.novaplay.module.studio.api.StudioApi;
import com.novaplay.module.studio.api.dto.StudioDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component("orderStudioGateway")
@RequiredArgsConstructor
public class OrderStudioGatewayImpl implements StudioGateway {

    private final StudioApi studioApi;

    @Override
    public boolean isActive(Long studioId) {
        return studioApi.isActive(studioId);
    }

    @Override
    public String getStudioNo(Long studioId) {
        return studioApi.getStudio(studioId).map(StudioDTO::getStudioNo).orElse(null);
    }

    @Override
    public String getStudioName(Long studioId) {
        return studioApi.getStudio(studioId).map(StudioDTO::getStudioName).orElse(null);
    }

    @Override
    public String getLogoUrl(Long studioId) {
        return studioApi.getStudio(studioId).map(StudioDTO::getLogoUrl).orElse(null);
    }
}
