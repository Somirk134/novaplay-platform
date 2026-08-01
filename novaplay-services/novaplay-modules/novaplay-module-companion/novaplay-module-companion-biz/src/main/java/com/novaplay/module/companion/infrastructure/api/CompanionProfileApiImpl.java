package com.novaplay.module.companion.infrastructure.api;

import com.novaplay.module.companion.api.CompanionProfileApi;
import com.novaplay.module.companion.api.dto.CompanionProfileDTO;
import com.novaplay.module.companion.domain.model.Companion;
import com.novaplay.module.companion.domain.model.CompanionStatistics;
import com.novaplay.module.companion.domain.repository.CompanionRepository;
import com.novaplay.module.companion.domain.repository.CompanionStatisticsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CompanionProfileApiImpl implements CompanionProfileApi {

    private final CompanionRepository companionRepository;
    private final CompanionStatisticsRepository statisticsRepository;

    @Override
    public Optional<CompanionProfileDTO> getProfile(Long companionId) {
        return companionRepository.findById(companionId).map(c -> {
            CompanionProfileDTO dto = new CompanionProfileDTO();
            dto.setCompanionId(c.getId());
            dto.setUserId(c.getUserId());
            dto.setCompanionNo(c.getCompanionNo().value());
            dto.setStatus(c.getStatus().name());
            dto.setIntro(c.getIntro() == null ? null : c.getIntro().value());
            dto.setAvatarUrl(c.avatarUrl() == null ? null : c.avatarUrl().value());
            dto.setCoverUrl(c.coverUrl() == null ? null : c.coverUrl().value());
            dto.setVoiceUrl(c.getVoiceUrl() == null ? null : c.getVoiceUrl().value());
            dto.setCompanionLevel(c.getCompanionLevel());
            statisticsRepository.findByCompanionId(companionId).ifPresent(s -> fillStats(dto, s));
            return dto;
        });
    }

    private void fillStats(CompanionProfileDTO dto, CompanionStatistics s) {
        dto.setAvgRating(s.getAvgRating() == null ? null : s.getAvgRating().doubleValue());
        dto.setOrderCount(s.getOrderCount());
    }
}
