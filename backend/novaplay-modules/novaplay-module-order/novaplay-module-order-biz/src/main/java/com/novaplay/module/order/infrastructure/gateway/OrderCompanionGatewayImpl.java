package com.novaplay.module.order.infrastructure.gateway;

import com.novaplay.module.companion.api.CompanionApi;
import com.novaplay.module.companion.api.CompanionPriceApi;
import com.novaplay.module.companion.api.CompanionQueryApi;
import com.novaplay.module.companion.api.dto.CompanionDTO;
import com.novaplay.module.companion.api.dto.ServicePriceDTO;
import com.novaplay.module.order.domain.gateway.CompanionGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component("orderCompanionGateway")
@RequiredArgsConstructor
public class OrderCompanionGatewayImpl implements CompanionGateway {

    private final CompanionApi companionApi;
    private final CompanionPriceApi companionPriceApi;
    private final CompanionQueryApi companionQueryApi;

    @Override
    public boolean isCertified(Long companionId) {
        return companionApi.isCertified(companionId);
    }

    @Override
    public Long getUserId(Long companionId) {
        return companionApi.getCompanion(companionId).map(CompanionDTO::getUserId).orElse(null);
    }

    @Override
    public String getCompanionNo(Long companionId) {
        return companionApi.getCompanion(companionId).map(CompanionDTO::getCompanionNo).orElse(null);
    }

    @Override
    public String getNickname(Long companionId) {
        return companionQueryApi.getBrief(companionId) == null ? null
                : companionQueryApi.getBrief(companionId).getNickname();
    }

    @Override
    public String getAvatarUrl(Long companionId) {
        return companionApi.getCompanion(companionId).map(CompanionDTO::getAvatarUrl).orElse(null);
    }

    @Override
    public Integer getCompanionLevel(Long companionId) {
        return companionApi.getCompanion(companionId).map(CompanionDTO::getCompanionLevel).orElse(null);
    }

    @Override
    public boolean hasService(Long companionId, Long serviceId) {
        if (serviceId == null) {
            return false;
        }
        List<ServicePriceDTO> prices = companionPriceApi.listPrices(serviceId);
        return prices != null && !prices.isEmpty();
    }

    @Override
    public List<ServicePriceDTO> listPrices(Long serviceId) {
        return companionPriceApi.listPrices(serviceId);
    }

    @Override
    public Optional<ServicePriceDTO> findPrice(Long serviceId, String pricingType) {
        return companionPriceApi.listPrices(serviceId).stream()
                .filter(p -> pricingType == null || pricingType.equals(p.getPricingType()))
                .findFirst();
    }

    @Override
    public String getServiceTitle(Long serviceId) {
        return "服务" + serviceId;
    }
}
