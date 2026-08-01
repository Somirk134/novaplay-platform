package com.novaplay.module.companion.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.List;

@Data
public class ScheduleDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long scheduleId;
    private Long companionId;
    private String scheduleName;
    private String scheduleType;
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
    private String status;
    private List<ScheduleSlotDTO> slots;
}
