package com.novaplay.module.studio.infrastructure.api;

import com.novaplay.module.studio.api.StudioApi;
import com.novaplay.module.studio.api.dto.StudioDTO;
import com.novaplay.module.studio.domain.model.Studio;
import com.novaplay.module.studio.domain.repository.StudioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StudioApiImpl implements StudioApi {

    private final StudioRepository studioRepository;

    @Override
    public Optional<StudioDTO> getStudio(Long studioId) {
        return studioRepository.findById(studioId).map(this::toDto);
    }

    @Override
    public boolean isActive(Long studioId) {
        return studioRepository.findById(studioId).map(Studio::isActive).orElse(false);
    }

    private StudioDTO toDto(Studio s) {
        StudioDTO dto = new StudioDTO();
        dto.setStudioId(s.getId());
        dto.setOwnerId(s.getOwnerId());
        dto.setStudioNo(s.getStudioNo().value());
        dto.setStudioName(s.getStudioName() == null ? null : s.getStudioName().value());
        dto.setLogoUrl(s.getLogoUrl() == null ? null : s.getLogoUrl().value());
        dto.setCoverUrl(s.coverUrl() == null ? null : s.coverUrl().value());
        dto.setIntro(s.getIntro() == null ? null : s.getIntro().value());
        dto.setNotice(s.notice() == null ? null : s.notice().value());
        dto.setStatus(s.getStatus().name());
        dto.setLevel(s.getLevel());
        dto.setMemberCount(s.getMemberCount());
        dto.setTotalIncome(s.getTotalIncome());
        dto.setAvgRating(s.getAvgRating());
        dto.setCreatedAt(s.getCreatedAt());
        return dto;
    }
}
