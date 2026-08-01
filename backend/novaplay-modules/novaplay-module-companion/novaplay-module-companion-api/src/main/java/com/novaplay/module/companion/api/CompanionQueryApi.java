package com.novaplay.module.companion.api;

import com.novaplay.module.companion.api.dto.CompanionBriefDTO;
import java.util.List;

public interface CompanionQueryApi {
    List<CompanionBriefDTO> listCertifiedCompanions(int limit);
    CompanionBriefDTO getBrief(Long companionId);
}
