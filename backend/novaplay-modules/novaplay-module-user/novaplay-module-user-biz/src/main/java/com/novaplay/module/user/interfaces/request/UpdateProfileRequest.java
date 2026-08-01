package com.novaplay.module.user.interfaces.request;

import lombok.Data;

import java.time.LocalDate;

/**
 * Update basic profile attributes; {@code null} keeps the current value.
 */
@Data
public class UpdateProfileRequest {

    /** Gender code: 0 unknown / 1 male / 2 female. */
    private Integer gender;

    private LocalDate birthday;

    private String province;

    private String city;

    private String signature;
}
