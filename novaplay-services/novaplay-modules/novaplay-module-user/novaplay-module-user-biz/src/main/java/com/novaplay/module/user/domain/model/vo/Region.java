package com.novaplay.module.user.domain.model.vo;

/**
 * Region value object (user_profile.province / city, 003 §5.2).
 *
 * <p>Country and district granularity are not modelled by the current
 * database design; see the Design Gap Report.
 */
public record Region(String province, String city) {

    public static Region empty() {
        return new Region(null, null);
    }

    public boolean isPresent() {
        return (province != null && !province.isBlank()) || (city != null && !city.isBlank());
    }
}
