package com.novaplay.module.order.domain.gateway;

import com.novaplay.module.companion.api.dto.ServicePriceDTO;

import java.util.List;
import java.util.Optional;

public interface CompanionGateway {

    boolean isCertified(Long companionId);

    Long getUserId(Long companionId);

    String getCompanionNo(Long companionId);

    String getNickname(Long companionId);

    String getAvatarUrl(Long companionId);

    Integer getCompanionLevel(Long companionId);

    boolean hasService(Long companionId, Long serviceId);

    List<ServicePriceDTO> listPrices(Long serviceId);

    Optional<ServicePriceDTO> findPrice(Long serviceId, String pricingType);

    String getServiceTitle(Long serviceId);
}
