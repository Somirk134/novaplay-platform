package com.novaplay.module.studio.api;

import com.novaplay.module.studio.api.dto.StudioMemberDTO;

import java.util.List;
import java.util.Optional;

public interface StudioMemberApi {

    Optional<StudioMemberDTO> getMember(Long studioId, Long companionId);

    List<StudioMemberDTO> listMembers(Long studioId);
}
