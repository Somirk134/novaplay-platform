package com.novaplay.module.user.application.command;

import java.time.LocalTime;

/**
 * Update notification switches and the do-not-disturb window; a
 * {@code null} switch keeps the current value.
 */
public record UpdateNotificationCommand(
        Boolean notifyOrder,
        Boolean notifyActivity,
        Boolean notifySocial,
        LocalTime dndStartTime,
        LocalTime dndEndTime) {
}
