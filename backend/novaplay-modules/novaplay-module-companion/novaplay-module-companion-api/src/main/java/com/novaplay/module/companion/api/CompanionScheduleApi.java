package com.novaplay.module.companion.api;

import com.novaplay.module.companion.api.dto.ScheduleDTO;
import java.util.List;

public interface CompanionScheduleApi {
    List<ScheduleDTO> listSchedules(Long companionId);
}
