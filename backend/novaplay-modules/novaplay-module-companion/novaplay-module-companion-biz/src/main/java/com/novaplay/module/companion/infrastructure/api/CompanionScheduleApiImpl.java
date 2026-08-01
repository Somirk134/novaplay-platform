package com.novaplay.module.companion.infrastructure.api;

import com.novaplay.module.companion.api.CompanionScheduleApi;
import com.novaplay.module.companion.api.dto.ScheduleDTO;
import com.novaplay.module.companion.api.dto.ScheduleSlotDTO;
import com.novaplay.module.companion.domain.model.CompanionSchedule;
import com.novaplay.module.companion.domain.model.ScheduleDetail;
import com.novaplay.module.companion.domain.repository.CompanionScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CompanionScheduleApiImpl implements CompanionScheduleApi {

    private final CompanionScheduleRepository scheduleRepository;

    @Override
    public List<ScheduleDTO> listSchedules(Long companionId) {
        return scheduleRepository.findByCompanionId(companionId).stream().map(this::toDto).toList();
    }

    private ScheduleDTO toDto(CompanionSchedule s) {
        ScheduleDTO dto = new ScheduleDTO();
        dto.setScheduleId(s.getId());
        dto.setCompanionId(s.getCompanionId());
        dto.setScheduleName(s.getScheduleName());
        dto.setScheduleType(s.getScheduleType().name());
        dto.setEffectiveFrom(s.getEffectiveFrom());
        dto.setEffectiveTo(s.getEffectiveTo());
        dto.setStatus(s.getStatus().name());
        dto.setSlots(s.details().stream().map(this::toSlot).toList());
        return dto;
    }

    private ScheduleSlotDTO toSlot(ScheduleDetail d) {
        ScheduleSlotDTO slot = new ScheduleSlotDTO();
        slot.setDayOfWeek(d.getDayOfWeek());
        slot.setStartTime(d.getStartTime());
        slot.setEndTime(d.getEndTime());
        slot.setAvailable(d.isAvailable());
        return slot;
    }
}
