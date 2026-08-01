package com.novaplay.module.search.domain.gateway;

import java.util.Map;
import java.util.Optional;

public interface CompanionIndexGateway {
    Optional<Map<String, Object>> fetchCompanion(Long companionId);
    Optional<Map<String, Object>> fetchService(Long serviceId);
}
