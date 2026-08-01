package com.novaplay.module.search.infrastructure.gateway;

import com.novaplay.module.search.domain.gateway.CompanionIndexGateway;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.Optional;

@Component("searchCompanionIndexGateway")
@Profile("standalone")
public class SearchStubCompanionGateway implements CompanionIndexGateway {
    @Override public Optional<Map<String, Object>> fetchCompanion(Long companionId) { return Optional.empty(); }
    @Override public Optional<Map<String, Object>> fetchService(Long serviceId) { return Optional.empty(); }
}
