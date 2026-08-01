package com.novaplay.module.companion.infrastructure.api;

import com.novaplay.module.companion.api.CompanionQueryApi;
import com.novaplay.module.companion.api.dto.CompanionBriefDTO;
import com.novaplay.module.companion.domain.gateway.UserGateway;
import com.novaplay.module.companion.domain.model.Companion;
import com.novaplay.module.companion.domain.repository.CompanionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CompanionQueryApiImpl implements CompanionQueryApi {

    private final CompanionRepository companionRepository;
    private final UserGateway userGateway;

    @Override
    public List<CompanionBriefDTO> listCertifiedCompanions(int limit) {
        return companionRepository.findCertified(limit).stream().map(this::toBrief).toList();
    }

    @Override
    public CompanionBriefDTO getBrief(Long companionId) {
        return companionRepository.findById(companionId).map(this::toBrief).orElse(null);
    }

    private CompanionBriefDTO toBrief(Companion c) {
        CompanionBriefDTO dto = new CompanionBriefDTO();
        dto.setCompanionId(c.getId());
        dto.setCompanionNo(c.getCompanionNo().value());
        dto.setNickname(userGateway.getNickname(c.getUserId()));
        dto.setAvatarUrl(c.avatarUrl() == null ? null : c.avatarUrl().value());
        dto.setStatus(c.getStatus().name());
        dto.setCompanionLevel(c.getCompanionLevel());
        return dto;
    }
}
