package com.novaplay.module.user.application.command;

import java.time.LocalDate;

/**
 * Update the editable basic profile attributes; {@code null} keeps the
 * current value.
 */
public record UpdateProfileCommand(
        Integer genderCode,
        LocalDate birthday,
        String province,
        String city,
        String signature) {
}
