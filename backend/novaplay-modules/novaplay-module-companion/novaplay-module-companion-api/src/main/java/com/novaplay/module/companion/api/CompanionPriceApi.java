package com.novaplay.module.companion.api;

import com.novaplay.module.companion.api.dto.ServicePriceDTO;
import java.util.List;

public interface CompanionPriceApi {
    List<ServicePriceDTO> listPrices(Long serviceId);
}
