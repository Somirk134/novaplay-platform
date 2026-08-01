package com.novaplay.module.companion.domain.model;

import com.novaplay.common.exception.BusinessException;
import com.novaplay.module.companion.domain.enums.CompanionErrorCode;
import com.novaplay.module.companion.domain.enums.ScheduleType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CompanionScheduleTest {

    @Test
    @DisplayName("create weekly schedule")
    void create() {
        CompanionSchedule schedule = CompanionSchedule.create(1L, "工作日", ScheduleType.WEEKLY,
                LocalDate.now(), null);
        assertThat(schedule.getScheduleType()).isEqualTo(ScheduleType.WEEKLY);
    }

    @Test
    @DisplayName("add non-conflicting slots")
    void addDetail() {
        CompanionSchedule schedule = CompanionSchedule.create(1L, "工作日", ScheduleType.WEEKLY,
                LocalDate.now(), null);
        schedule.addDetail(ScheduleDetail.slot(1L, 1L, 1, LocalTime.of(9, 0), LocalTime.of(12, 0)));
        schedule.addDetail(ScheduleDetail.slot(1L, 1L, 1, LocalTime.of(14, 0), LocalTime.of(18, 0)));
        assertThat(schedule.details()).hasSize(2);
    }

    @Test
    @DisplayName("conflicting slots throw")
    void conflict() {
        CompanionSchedule schedule = CompanionSchedule.create(1L, "工作日", ScheduleType.WEEKLY,
                LocalDate.now(), null);
        schedule.addDetail(ScheduleDetail.slot(1L, 1L, 1, LocalTime.of(9, 0), LocalTime.of(12, 0)));
        BusinessException ex = assertThrows(BusinessException.class, () ->
                schedule.addDetail(ScheduleDetail.slot(1L, 1L, 1, LocalTime.of(11, 0), LocalTime.of(13, 0))));
        assertThat(ex.getCode()).isEqualTo(CompanionErrorCode.SCHEDULE_CONFLICT.getCode());
    }
}
