package com.novaplay.module.companion.infrastructure.api;

import com.novaplay.module.companion.api.CompanionPriceApi;
import com.novaplay.module.companion.api.dto.ServicePriceDTO;
import com.novaplay.module.companion.domain.model.CompanionService;
import com.novaplay.module.companion.domain.model.ServicePrice;
import com.novaplay.module.companion.domain.repository.CompanionServiceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CompanionPriceApiImpl implements CompanionPriceApi {

    private final CompanionServiceRepository serviceRepository;

    @Override
    public List<ServicePriceDTO> listPrices(Long serviceId) {
        return serviceRepository.findById(serviceId)
                .map(s -> s.prices().stream().map(p -> toDto(s, p)).toList())
                .orElse(Collections.emptyList());
    }

    private ServicePriceDTO toDto(CompanionService s, ServicePrice p) {
        ServicePriceDTO dto = new ServicePriceDTO();
        dto.setPriceId(p.getId());
        dto.setPricingType(p.getPricingType().name());
        dto.setPricingLabel(p.getPricingLabel());
        dto.setUnitPrice(p.getUnitPrice());
        dto.setDefaultPrice(p.isDefaultPrice());
        return dto;
    }
}
