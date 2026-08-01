package com.novaplay.module.search.infrastructure.gateway;

import com.novaplay.module.companion.api.CompanionQueryApi;
import com.novaplay.module.companion.api.dto.CompanionBriefDTO;
import com.novaplay.module.search.domain.gateway.CompanionIndexGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Component("searchCompanionIndexGateway")
@Profile("!standalone")
@RequiredArgsConstructor
public class CompanionIndexGatewayImpl implements CompanionIndexGateway {
    private final CompanionQueryApi companionQueryApi;

    @Override
    public Optional<Map<String, Object>> fetchCompanion(Long companionId) {
        CompanionBriefDTO dto = companionQueryApi.getBrief(companionId);
        if (dto == null) return Optional.empty();
        Map<String, Object> map = new HashMap<>();
        map.put("bizId", dto.getCompanionId());
        map.put("title", dto.getNickname());
        map.put("docType", "COMPANION");
        return Optional.of(map);
    }

    @Override
    public Optional<Map<String, Object>> fetchService(Long serviceId) {
        return Optional.empty();
    }
}
