package com.novaplay.module.companion.api;

import com.novaplay.module.companion.api.dto.CompanionProfileDTO;
import java.util.Optional;

public interface CompanionProfileApi {
    Optional<CompanionProfileDTO> getProfile(Long companionId);
}
