package com.novaplay.module.companion.api;

import com.novaplay.module.companion.api.dto.CompanionDTO;
import java.util.Optional;

public interface CompanionApi {
    Optional<CompanionDTO> getCompanion(Long companionId);
    Optional<CompanionDTO> getCompanionByUserId(Long userId);
    boolean isCertified(Long companionId);
}
