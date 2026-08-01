package com.novaplay.module.studio.infrastructure.api;

import com.novaplay.module.studio.api.StudioMemberApi;
import com.novaplay.module.studio.api.dto.StudioMemberDTO;
import com.novaplay.module.studio.application.dto.StudioMemberDetailDTO;
import com.novaplay.module.studio.application.service.StudioQueryApplicationService;
import com.novaplay.module.studio.domain.model.StudioMember;
import com.novaplay.module.studio.domain.repository.StudioMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class StudioMemberApiImpl implements StudioMemberApi {

    private final StudioMemberRepository memberRepository;
    private final StudioQueryApplicationService queryApplicationService;

    @Override
    public Optional<StudioMemberDTO> getMember(Long studioId, Long companionId) {
        return memberRepository.findByStudioIdAndCompanionId(studioId, companionId).map(this::toDto);
    }

    @Override
    public List<StudioMemberDTO> listMembers(Long studioId) {
        return queryApplicationService.listMembers(studioId).stream().map(this::toDto).toList();
    }

    private StudioMemberDTO toDto(StudioMember member) {
        StudioMemberDTO dto = new StudioMemberDTO();
        dto.setMemberId(member.getId());
        dto.setStudioId(member.getStudioId());
        dto.setCompanionId(member.getCompanionId());
        dto.setUserId(member.getUserId());
        dto.setRole(member.getRole().name());
        dto.setShareRatio(member.getShareRatio());
        dto.setStatus(member.getStatus().name());
        dto.setSortOrder(member.sortOrder());
        dto.setJoinedAt(member.getJoinedAt());
        return dto;
    }

    private StudioMemberDTO toDto(StudioMemberDetailDTO detail) {
        StudioMemberDTO dto = new StudioMemberDTO();
        dto.setMemberId(detail.getMemberId());
        dto.setStudioId(null);
        dto.setCompanionId(detail.getCompanionId());
        dto.setUserId(detail.getUserId());
        dto.setRole(detail.getRole());
        dto.setShareRatio(detail.getShareRatio());
        dto.setStatus(detail.getStatus());
        dto.setSortOrder(detail.getSortOrder());
        dto.setJoinedAt(detail.getJoinedAt());
        return dto;
    }
}
