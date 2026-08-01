package com.novaplay.module.companion.api.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalTime;

@Data
public class ScheduleSlotDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Integer dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;
    private boolean available;
}
