package com.novaplay.module.companion.domain.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalTime;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ScheduleDetail {
    private Long id;
    private Long scheduleId;
    private Long companionId;
    private int dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;
    private boolean available;

    public static ScheduleDetail slot(Long scheduleId, Long companionId, int dayOfWeek,
                                      LocalTime start, LocalTime end) {
        return ScheduleDetail.builder()
                .scheduleId(scheduleId)
                .companionId(companionId)
                .dayOfWeek(dayOfWeek)
                .startTime(start)
                .endTime(end)
                .available(true)
                .build();
    }

    public boolean overlaps(ScheduleDetail other) {
        if (dayOfWeek != other.dayOfWeek) {
            return false;
        }
        return startTime.isBefore(other.endTime) && other.startTime.isBefore(endTime);
    }
}
