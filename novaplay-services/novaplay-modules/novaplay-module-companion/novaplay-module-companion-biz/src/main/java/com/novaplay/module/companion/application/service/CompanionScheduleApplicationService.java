package com.novaplay.module.companion.application.service;

import com.novaplay.common.event.DomainEventPublisher;
import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.application.command.UpdateScheduleCommand;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import com.novaplay.module.companion.domain.enums.ScheduleType;
import com.novaplay.module.companion.domain.event.CompanionScheduleChangedEvent;
import com.novaplay.module.companion.domain.gateway.CompanionCacheGateway;
import com.novaplay.module.companion.domain.model.CompanionSchedule;
import com.novaplay.module.companion.domain.model.ScheduleDetail;
import com.novaplay.module.companion.domain.repository.CompanionRepository;
import com.novaplay.module.companion.domain.repository.CompanionScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CompanionScheduleApplicationService {

    private final CompanionRepository companionRepository;
    private final CompanionScheduleRepository scheduleRepository;
    private final CompanionCacheGateway cacheGateway;
    private final DomainEventPublisher eventPublisher;

    @Transactional(rollbackFor = Exception.class)
    public Long updateSchedule(UpdateScheduleCommand cmd) {
        companionRepository.findById(cmd.getCompanionId())
                .orElseThrow(() -> new BusinessException(CompanionErrorCode.COMPANION_NOT_FOUND));

        CompanionSchedule schedule;
        if (cmd.getScheduleId() != null) {
            schedule = scheduleRepository.findById(cmd.getScheduleId())
                    .orElseThrow(() -> new BusinessException(CompanionErrorCode.SCHEDULE_NOT_FOUND));
            if (!schedule.getCompanionId().equals(cmd.getCompanionId())) {
                throw new BusinessException(CompanionErrorCode.SCHEDULE_NOT_FOUND);
            }
            if (cmd.getScheduleName() != null) {
                schedule = copySchedule(schedule, cmd.getScheduleName(),
                        cmd.getScheduleType() != null ? ScheduleType.valueOf(cmd.getScheduleType()) : schedule.getScheduleType(),
                        cmd.getEffectiveFrom() != null ? cmd.getEffectiveFrom() : schedule.getEffectiveFrom(),
                        cmd.getEffectiveTo() != null ? cmd.getEffectiveTo() : schedule.getEffectiveTo(),
                        schedule.details());
            }
        } else {
            ScheduleType type = cmd.getScheduleType() != null
                    ? ScheduleType.valueOf(cmd.getScheduleType()) : ScheduleType.WEEKLY;
            schedule = CompanionSchedule.create(cmd.getCompanionId(),
                    cmd.getScheduleName() != null ? cmd.getScheduleName() : "默认排班",
                    type, cmd.getEffectiveFrom(), cmd.getEffectiveTo());
        }

        CompanionSchedule updated = applySlots(schedule, cmd);
        if (cmd.getScheduleId() != null) {
            scheduleRepository.update(updated);
            updated = scheduleRepository.findById(schedule.getId()).orElse(updated);
        } else {
            updated = scheduleRepository.save(updated);
        }

        eventPublisher.publish(new CompanionScheduleChangedEvent(updated.getId(), cmd.getCompanionId()));
        cacheGateway.evictSchedule(cmd.getCompanionId());
        return updated.getId();
    }

    private CompanionSchedule applySlots(CompanionSchedule schedule, UpdateScheduleCommand cmd) {
        if (cmd.getSlots() == null) {
            return schedule;
        }
        CompanionSchedule rebuilt = copySchedule(schedule, schedule.getScheduleName(),
                schedule.getScheduleType(), schedule.getEffectiveFrom(), schedule.getEffectiveTo(), List.of());
        Long scheduleId = schedule.getId() != null ? schedule.getId() : 0L;
        for (UpdateScheduleCommand.SlotItem slot : cmd.getSlots()) {
            rebuilt.addDetail(ScheduleDetail.builder()
                    .scheduleId(scheduleId)
                    .companionId(schedule.getCompanionId())
                    .dayOfWeek(slot.getDayOfWeek())
                    .startTime(slot.getStartTime())
                    .endTime(slot.getEndTime())
                    .available(slot.getAvailable() == null || slot.getAvailable())
                    .build());
        }
        if (schedule.getId() != null) {
            rebuilt = CompanionSchedule.builder()
                    .id(schedule.getId())
                    .companionId(rebuilt.getCompanionId())
                    .scheduleName(rebuilt.getScheduleName())
                    .scheduleType(rebuilt.getScheduleType())
                    .effectiveFrom(rebuilt.getEffectiveFrom())
                    .effectiveTo(rebuilt.getEffectiveTo())
                    .timezone(rebuilt.getTimezone())
                    .status(rebuilt.getStatus())
                    .details(rebuilt.details())
                    .build();
        }
        return rebuilt;
    }

    private CompanionSchedule copySchedule(CompanionSchedule schedule, String name, ScheduleType type,
                                           java.time.LocalDate from, java.time.LocalDate to,
                                           List<ScheduleDetail> details) {
        return CompanionSchedule.builder()
                .id(schedule.getId())
                .companionId(schedule.getCompanionId())
                .scheduleName(name)
                .scheduleType(type)
                .effectiveFrom(from)
                .effectiveTo(to)
                .timezone(schedule.getTimezone())
                .status(schedule.getStatus())
                .details(new ArrayList<>(details))
                .build();
    }
}
