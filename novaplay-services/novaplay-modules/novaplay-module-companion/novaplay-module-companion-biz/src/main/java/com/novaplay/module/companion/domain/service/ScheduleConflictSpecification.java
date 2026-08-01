package com.novaplay.module.companion.domain.service;

import com.novaplay.module.companion.domain.model.ScheduleDetail;

import java.util.List;

public final class ScheduleConflictSpecification {

    private ScheduleConflictSpecification() {
    }

    public static boolean hasConflict(List<ScheduleDetail> existing, ScheduleDetail candidate) {
        return existing.stream().anyMatch(candidate::overlaps);
    }
}
