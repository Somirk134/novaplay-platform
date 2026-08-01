package com.novaplay.module.marketing.domain.factory;

import com.novaplay.module.marketing.domain.model.CheckInRecord;

import java.time.LocalDate;

public final class CheckInFactory {

    private CheckInFactory() {
    }

    public static CheckInRecord checkIn(Long userId, LocalDate checkinDate, int continuousDays) {
        return CheckInRecord.checkIn(userId, checkinDate, continuousDays);
    }

    public static int resolveContinuousDays(LocalDate checkinDate, LocalDate previousDate, int previousStreak) {
        if (previousDate == null) {
            return 1;
        }
        if (previousDate.plusDays(1).equals(checkinDate)) {
            return previousStreak + 1;
        }
        return 1;
    }
}
