package com.novaplay.module.companion.infrastructure.api;

import com.novaplay.module.companion.api.CompanionApi;
import com.novaplay.module.companion.api.dto.CompanionDTO;
import com.novaplay.module.companion.domain.model.Companion;
import com.novaplay.module.companion.domain.repository.CompanionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CompanionApiImpl implements CompanionApi {

    private final CompanionRepository companionRepository;

    @Override
    public Optional<CompanionDTO> getCompanion(Long companionId) {
        return companionRepository.findById(companionId).map(this::toDto);
    }

    @Override
    public Optional<CompanionDTO> getCompanionByUserId(Long userId) {
        return companionRepository.findByUserId(userId).map(this::toDto);
    }

    @Override
    public boolean isCertified(Long companionId) {
        return companionRepository.findById(companionId).map(Companion::isCertified).orElse(false);
    }

    private CompanionDTO toDto(Companion c) {
        CompanionDTO dto = new CompanionDTO();
        dto.setCompanionId(c.getId());
        dto.setUserId(c.getUserId());
        dto.setCompanionNo(c.getCompanionNo().value());
        dto.setStatus(c.getStatus().name());
        dto.setIntro(c.getIntro() == null ? null : c.getIntro().value());
        dto.setAvatarUrl(c.avatarUrl() == null ? null : c.avatarUrl().value());
        dto.setCoverUrl(c.coverUrl() == null ? null : c.coverUrl().value());
        dto.setCompanionLevel(c.getCompanionLevel());
        dto.setCertifiedAt(c.getCertifiedAt());
        return dto;
    }
}
