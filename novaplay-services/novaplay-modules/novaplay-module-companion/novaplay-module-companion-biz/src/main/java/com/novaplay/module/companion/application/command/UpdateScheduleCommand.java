package com.novaplay.module.companion.application.command;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Data
public class UpdateScheduleCommand {
    private Long companionId;
    private Long scheduleId;
    private String scheduleName;
    private String scheduleType;
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
    private List<SlotItem> slots;

    @Data
    public static class SlotItem {
        private Integer dayOfWeek;
        private LocalTime startTime;
        private LocalTime endTime;
        private Boolean available;
    }
}
