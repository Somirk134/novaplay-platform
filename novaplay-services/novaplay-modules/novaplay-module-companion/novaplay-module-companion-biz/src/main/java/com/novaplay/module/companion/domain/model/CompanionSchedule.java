package com.novaplay.module.companion.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import com.novaplay.module.companion.domain.enums.ScheduleStatus;
import com.novaplay.module.companion.domain.enums.ScheduleType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CompanionSchedule {

    private Long id;
    private Long companionId;
    private String scheduleName;
    private ScheduleType scheduleType;
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
    private String timezone;
    private ScheduleStatus status;
    @Builder.Default
    private List<ScheduleDetail> details = new ArrayList<>();

    public static CompanionSchedule create(Long companionId, String name, ScheduleType type,
                                           LocalDate from, LocalDate to) {
        return CompanionSchedule.builder()
                .companionId(companionId)
                .scheduleName(name)
                .scheduleType(type)
                .effectiveFrom(from)
                .effectiveTo(to)
                .timezone("Asia/Shanghai")
                .status(ScheduleStatus.ENABLED)
                .details(new ArrayList<>())
                .build();
    }

    public void addDetail(ScheduleDetail detail) {
        for (ScheduleDetail existing : details) {
            if (existing.overlaps(detail)) {
                throw new BusinessException(CompanionErrorCode.SCHEDULE_CONFLICT);
            }
        }
        details.add(detail);
    }

    public List<ScheduleDetail> details() {
        return Collections.unmodifiableList(details);
    }

    public void disable() {
        this.status = ScheduleStatus.DISABLED;
    }
}
