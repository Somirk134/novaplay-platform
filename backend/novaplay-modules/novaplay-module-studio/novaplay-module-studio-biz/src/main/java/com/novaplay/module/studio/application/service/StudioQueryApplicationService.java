package com.novaplay.module.studio.application.service;

import com.novaplay.common.cache.CacheService;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.studio.api.dto.StudioBriefDTO;
import com.novaplay.module.studio.application.dto.StudioDetailDTO;
import com.novaplay.module.studio.application.dto.StudioMemberDetailDTO;
import com.novaplay.module.studio.application.query.StudioDetailQuery;
import com.novaplay.module.studio.application.support.StudioCacheKeys;
import com.novaplay.module.studio.domain.enums.StudioErrorCode;
import com.novaplay.module.studio.domain.gateway.UserGateway;
import com.novaplay.module.studio.domain.model.Studio;
import com.novaplay.module.studio.domain.model.StudioMember;
import com.novaplay.module.studio.domain.repository.StudioMemberRepository;
import com.novaplay.module.studio.domain.repository.StudioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StudioQueryApplicationService {

    private final StudioRepository studioRepository;
    private final StudioMemberRepository memberRepository;
    private final UserGateway userGateway;
    private final CacheService cacheService;

    public StudioDetailDTO getDetail(StudioDetailQuery query) {
        String cacheKey = StudioCacheKeys.detail(query.getStudioId());
        Optional<StudioDetailDTO> cached = cacheService.get(cacheKey, StudioDetailDTO.class);
        if (cached.isPresent()) {
            return cached.get();
        }
        Studio studio = studioRepository.findById(query.getStudioId())
                .orElseThrow(() -> new BusinessException(StudioErrorCode.STUDIO_NOT_FOUND));
        StudioDetailDTO dto = toDetailDTO(studio);
        cacheService.set(cacheKey, dto, StudioCacheKeys.DETAIL_TTL);
        return dto;
    }

    public String getNotice(Long studioId) {
        String cacheKey = StudioCacheKeys.notice(studioId);
        Optional<String> cached = cacheService.get(cacheKey, String.class);
        if (cached.isPresent()) {
            return cached.get();
        }
        Studio studio = studioRepository.findById(studioId)
                .orElseThrow(() -> new BusinessException(StudioErrorCode.STUDIO_NOT_FOUND));
        String notice = studio.notice() == null ? null : studio.notice().value();
        if (notice != null) {
            cacheService.set(cacheKey, notice, StudioCacheKeys.NOTICE_TTL);
        }
        return notice;
    }

    public List<StudioMemberDetailDTO> listMembers(Long studioId) {
        String cacheKey = StudioCacheKeys.member(studioId);
        Optional<List> cached = cacheService.get(cacheKey, List.class);
        if (cached.isPresent()) {
            return (List<StudioMemberDetailDTO>) cached.get();
        }
        List<StudioMemberDetailDTO> members = memberRepository.findByStudioId(studioId).stream()
                .map(this::toMemberDTO).toList();
        cacheService.set(cacheKey, members, StudioCacheKeys.MEMBER_TTL);
        return members;
    }

    public List<StudioBriefDTO> listHotStudios(int limit) {
        Optional<List> cached = cacheService.get(StudioCacheKeys.HOT, List.class);
        if (cached.isPresent()) {
            return (List<StudioBriefDTO>) cached.get();
        }
        List<StudioBriefDTO> list = studioRepository.findActive(limit).stream()
                .map(this::toBriefDTO).toList();
        cacheService.set(StudioCacheKeys.HOT, list, StudioCacheKeys.HOT_TTL);
        return list;
    }

    public List<StudioBriefDTO> listRecommendedStudios(int limit) {
        Optional<List> cached = cacheService.get(StudioCacheKeys.RECOMMEND, List.class);
        if (cached.isPresent()) {
            return (List<StudioBriefDTO>) cached.get();
        }
        List<StudioBriefDTO> list = studioRepository.findRecommended(limit).stream()
                .map(this::toBriefDTO).toList();
        cacheService.set(StudioCacheKeys.RECOMMEND, list, StudioCacheKeys.RECOMMEND_TTL);
        return list;
    }

    private StudioDetailDTO toDetailDTO(Studio studio) {
        return StudioDetailDTO.builder()
                .studioId(studio.getId())
                .ownerId(studio.getOwnerId())
                .studioNo(studio.getStudioNo().value())
                .studioName(studio.getStudioName() == null ? null : studio.getStudioName().value())
                .logoUrl(studio.getLogoUrl() == null ? null : studio.getLogoUrl().value())
                .coverUrl(studio.coverUrl() == null ? null : studio.coverUrl().value())
                .intro(studio.getIntro() == null ? null : studio.getIntro().value())
                .notice(studio.notice() == null ? null : studio.notice().value())
                .status(studio.getStatus().name())
                .level(studio.getLevel())
                .memberCount(studio.getMemberCount())
                .totalIncome(studio.getTotalIncome())
                .avgRating(studio.getAvgRating())
                .createdAt(studio.getCreatedAt())
                .members(listMembers(studio.getId()))
                .build();
    }

    private StudioMemberDetailDTO toMemberDTO(StudioMember member) {
        return StudioMemberDetailDTO.builder()
                .memberId(member.getId())
                .companionId(member.getCompanionId())
                .userId(member.getUserId())
                .role(member.getRole().name())
                .shareRatio(member.getShareRatio())
                .status(member.getStatus().name())
                .sortOrder(member.sortOrder())
                .joinedAt(member.getJoinedAt())
                .nickname(userGateway.getNickname(member.getUserId()))
                .build();
    }

    private StudioBriefDTO toBriefDTO(Studio studio) {
        StudioBriefDTO dto = new StudioBriefDTO();
        dto.setStudioId(studio.getId());
        dto.setStudioNo(studio.getStudioNo().value());
        dto.setStudioName(studio.getStudioName() == null ? null : studio.getStudioName().value());
        dto.setLogoUrl(studio.getLogoUrl() == null ? null : studio.getLogoUrl().value());
        dto.setStatus(studio.getStatus().name());
        dto.setLevel(studio.getLevel());
        dto.setMemberCount(studio.getMemberCount());
        dto.setAvgRating(studio.getAvgRating());
        return dto;
    }
}
